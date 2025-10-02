package tbank.academy.scala.hangman.service

import cats.Applicative
import cats.effect.unsafe.implicits.*
import cats.mtl.Stateful
import org.scalatest.Assertion
import org.scalatest.flatspec.AnyFlatSpec
import tbank.academy.scala.hangman.Interpreter
import tbank.academy.scala.hangman.domain.service.{GameEngine, GameState, InteractiveController, InteractiveSession}

import scala.collection.mutable

class InteractiveSessionSpec extends AnyFlatSpec {
  trait mocks {
    val inQueue: mutable.Queue[String]  = mutable.Queue.empty
    val outQueue: mutable.Queue[String] = mutable.Queue.empty

    val controller: InteractiveController[Interpreter] = new InteractiveController {
      override def nextInput: Interpreter[String] = Applicative[Interpreter].pure(inQueue.dequeue())

      override def wrongInput: Interpreter[Unit] = Applicative[Interpreter].pure(outQueue.enqueue("wrong input"))

      override def showProgress: Interpreter[Unit] = for {
        GameState(currentWord, _, _, _, _, _) <- Stateful[Interpreter, GameState].get
      } yield outQueue.enqueue(currentWord)

      override def win: Interpreter[Unit] = Applicative[Interpreter].pure(outQueue.enqueue("win"))

      override def lose: Interpreter[Unit] = Applicative[Interpreter].pure(outQueue.enqueue("lose"))
    }
  }

  def hangmanTest(
      guessedWord: String,
      input: mutable.Queue[String],
      expectedOutput: mutable.Queue[String],
      expectedInput: mutable.Queue[String]
  ): (Assertion, Assertion) = {
    val mocks = new mocks {
      override val inQueue: mutable.Queue[String]  = input
    }

    InteractiveSession(mocks.controller, GameEngine()).start.run(GameState.of(guessedWord)).value.void.unsafeRunSync()

    (assert(mocks.outQueue == expectedOutput), assert(mocks.inQueue == expectedInput))
  }

  "Interactive session" should "update game state" in hangmanTest(
    guessedWord = "ааб",
    input = mutable.Queue("а", "б", "в"),
    expectedOutput = mutable.Queue("***", "аа*", "win"),
    expectedInput = mutable.Queue("в")
  )

  it should "should ignore case and spaces" in hangmanTest(
      guessedWord = "ааб",
      input = mutable.Queue("   А   ", " б ", " В"),
      expectedOutput = mutable.Queue("***", "аа*", "win"),
      expectedInput = mutable.Queue(" В")
  )

  it should "interrupt wrong input" in hangmanTest(
    guessedWord = "ааб",
    input = mutable.Queue("а", "слово", "б"),
    expectedOutput = mutable.Queue("***", "аа*", "wrong input", "win"),
    expectedInput = mutable.Queue.empty
  )

  it should "lose" in hangmanTest(
    guessedWord = "а",
    input = mutable.Queue("б", "в", "г", "д", "е", "ж", "з"),
    expectedOutput = mutable.Queue((1 to 7).map(_ => "*")*) :+ "lose",
    expectedInput = mutable.Queue.empty
  )

  it should "skip incorrect letter entered before" in hangmanTest(
    guessedWord = "а",
    input = mutable.Queue((1 to 7).map(_ => "б")*) :+ "а",
    expectedOutput = mutable.Queue((1 to 8).map(_ => "*")*) :+ "win",
    expectedInput = mutable.Queue.empty
  )

  it should "skip correct letter entered before" in hangmanTest(
    guessedWord = "а",
    input = mutable.Queue((1 to 7).map(_ => "б")*) :+ "а",
    expectedOutput = mutable.Queue((1 to 8).map(_ => "*")*) :+ "win",
    expectedInput = mutable.Queue.empty
  )

  it should "real user game" in hangmanTest(
    guessedWord = "ананас",
    input = mutable.Queue("с", "р", "п", "м", "а", "н"),
    expectedOutput = mutable.Queue("******", "*****с", "*****с", "*****с", "*****с", "а*а*ас", "win"),
    expectedInput = mutable.Queue.empty
  )
}
