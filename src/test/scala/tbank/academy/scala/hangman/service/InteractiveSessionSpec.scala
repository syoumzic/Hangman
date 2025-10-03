package tbank.academy.scala.hangman.service

import cats.data.{EitherT, StateT}
import cats.effect.{IO, Ref}
import cats.effect.unsafe.implicits.*
import cats.mtl.Stateful
import org.scalatest.Assertion
import org.scalatest.flatspec.AnyFlatSpec
import tbank.academy.scala.hangman.Interpreter
import tbank.academy.scala.hangman.domain.service.{GameEngine, GameState, InteractiveSession}

import scala.collection.immutable.Queue
import cats.implicits.*
import tbank.academy.scala.hangman.presentation.InteractiveController

class InteractiveSessionSpec extends AnyFlatSpec {
  def hangmanTest(
      guessedWord: String,
      input: Queue[String],
      expectedOutput: Queue[String],
      expectedInput: Queue[String]
  ): (Assertion, Assertion) = {
    (for {
      outQueueRef <- Ref.of[IO, Queue[String]](Queue.empty)
      inQueueRef  <- Ref.of[IO, Queue[String]](input)
      controller  <- IO.pure(new InteractiveController[Interpreter] {
        override def nextInput: Interpreter[String] = StateT.liftF(EitherT.liftF(inQueueRef.modify(_.dequeue.swap)))

        override def wrongInput: Interpreter[Unit] =
          StateT.liftF(EitherT.liftF(outQueueRef.update(_.enqueue("wrong input"))))

        override def showProgress: Interpreter[Unit] = for {
          GameState(currentWord, _, _, _, _, _) <- Stateful[Interpreter, GameState].get
          _ <- StateT.liftF(EitherT.liftF(outQueueRef.update(_.enqueue(currentWord))))
        } yield ()

        def lose: Interpreter[Unit] = for {
          GameState(currentWord, _, _, _, _, _) <- Stateful[Interpreter, GameState].get
          _                                     <- StateT.liftF(EitherT.liftF(outQueueRef.update(_.enqueue("lose"))))
        } yield ()

        def win: Interpreter[Unit] = for {
          GameState(currentWord, _, _, _, _, _) <- Stateful[Interpreter, GameState].get
          _                                     <- StateT.liftF(EitherT.liftF(outQueueRef.update(_.enqueue("win"))))
        } yield ()
      })
      gameEngine  <- GameEngine.build
      gameSession <- InteractiveSession.build(controller, gameEngine)
      initialState = GameState.of(guessedWord)
      _        <- gameSession.start.run(initialState).value
      outQueue <- outQueueRef.get
      inQueue  <- inQueueRef.get
    } yield (assert(outQueue == expectedOutput), assert(inQueue == expectedInput))).unsafeRunSync()
  }

  "Interactive session" should "update game state" in hangmanTest(
    guessedWord = "ааб",
    input = Queue("а", "б", "в"),
    expectedOutput = Queue("***", "аа*", "win"),
    expectedInput = Queue("в")
  )

  it should "should ignore case and spaces" in hangmanTest(
    guessedWord = "ааб",
    input = Queue("   А   ", " б ", " В"),
    expectedOutput = Queue("***", "аа*", "win"),
    expectedInput = Queue(" В")
  )

  it should "interrupt wrong input" in hangmanTest(
    guessedWord = "ааб",
    input = Queue("а", "слово", "б"),
    expectedOutput = Queue("***", "аа*", "wrong input", "win"),
    expectedInput = Queue.empty
  )

  it should "lose" in hangmanTest(
    guessedWord = "а",
    input = Queue("б", "в", "г", "д", "е", "ж", "з"),
    expectedOutput = Queue((1 to 7).toList.as("*")*) :+ "lose",
    expectedInput = Queue.empty
  )

  it should "skip incorrect letter entered before" in hangmanTest(
    guessedWord = "а",
    input = Queue((1 to 7).toList.as("б")*) :+ "а",
    expectedOutput = Queue((1 to 8).toList.as("*")*) :+ "win",
    expectedInput = Queue.empty
  )

  it should "skip correct letter entered before" in hangmanTest(
    guessedWord = "а",
    input = Queue((1 to 7).toList.as("б")*) :+ "а",
    expectedOutput = Queue((1 to 8).toList.as("*")*) :+ "win",
    expectedInput = Queue.empty
  )

  it should "real user game" in hangmanTest(
    guessedWord = "ананас",
    input = Queue("с", "р", "п", "м", "а", "н"),
    expectedOutput = Queue("******", "*****с", "*****с", "*****с", "*****с", "а*а*ас", "win"),
    expectedInput = Queue.empty
  )
}
