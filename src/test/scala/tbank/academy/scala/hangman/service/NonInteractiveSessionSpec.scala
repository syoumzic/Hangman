package tbank.academy.scala.hangman.service

import cats.data.{EitherT, StateT}
import cats.effect.unsafe.implicits.*
import cats.effect.{IO, Ref}
import cats.mtl.Stateful
import org.scalatest.Assertion
import org.scalatest.flatspec.AnyFlatSpec
import tbank.academy.scala.hangman.Interpreter
import tbank.academy.scala.hangman.domain.service.{GameEngine, GameState, NonInteractiveSession}
import tbank.academy.scala.hangman.presentation.NonInteractiveController

import scala.collection.immutable.Queue

class NonInteractiveSessionSpec extends AnyFlatSpec {
  def test(guessedWord: String, inputLetters: String, expectedOutput: String): (Assertion, Assertion) = {
    (for {
      outQueueRef <- Ref.of[IO, Queue[String]](Queue.empty)
      controller  <- IO.pure(new NonInteractiveController[Interpreter] {
        def win: Interpreter[Unit] = for {
          GameState(currentWord, _, _, _, _, _) <- Stateful[Interpreter, GameState].get
          _ <- StateT.liftF(EitherT.liftF(outQueueRef.update(_.enqueue(s"$currentWord win"))))
        } yield ()

        def lose: Interpreter[Unit] = for {
          GameState(currentWord, _, _, _, _, _) <- Stateful[Interpreter, GameState].get
          _ <- StateT.liftF(EitherT.liftF(outQueueRef.update(_.enqueue(s"$currentWord lose"))))
        } yield ()

        def wrongInput: Interpreter[Unit] = StateT.liftF(EitherT.liftF(outQueueRef.update(_.enqueue("wrong input"))))
      })
      gameEngine  <- GameEngine.build
      gameSession <- NonInteractiveSession.build(controller, gameEngine)
      initialState = GameState.of(guessedWord)
      _        <- gameSession.start(inputLetters.toList).run(initialState).value
      outQueue <- outQueueRef.get
    } yield (assert(outQueue.tail == Nil), assert(outQueue.head == expectedOutput))).unsafeRunSync()
  }

  "Noninteractive session" should "Угаданы все буквы, кроме одной" in test(
    guessedWord = "волокно",
    inputLetters = "толкн",
    expectedOutput = "*олокно lose"
  )

  it should "Угаданы все буквы" in test(
    guessedWord = "привет",
    inputLetters = "привет",
    expectedOutput = "привет win"
  )

  it should "Угаданы все буквы (не обязательно в том же порядке)" in test(
    guessedWord = "привет",
    inputLetters = "ивтепр",
    expectedOutput = "привет win"
  )

  it should "Не угаданы все буквы, кроме последней" in test(
    guessedWord = "волокно",
    inputLetters = "барахло",
    expectedOutput = "*оло**о lose"
  )

  it should "Слово частично угадано" in test(
    guessedWord = "тестирование",
    inputLetters = "теиров",
    expectedOutput = "те*тиров**ие lose"
  )

  it should "Слово пустое угадано" in test(
    guessedWord = "",
    inputLetters = "",
    expectedOutput = " win"
  )
}
