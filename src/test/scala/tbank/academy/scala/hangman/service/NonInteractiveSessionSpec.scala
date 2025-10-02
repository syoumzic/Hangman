package tbank.academy.scala.hangman.service

import cats.Applicative
import cats.effect.unsafe.implicits.*
import cats.mtl.Stateful
import org.scalatest.Assertion
import org.scalatest.flatspec.AnyFlatSpec
import tbank.academy.scala.hangman.Interpreter
import tbank.academy.scala.hangman.domain.service.{
  GameEngine,
  GameState,
  NonInteractiveController,
  NonInteractiveSession
}

import scala.collection.mutable

class NonInteractiveSessionSpec extends AnyFlatSpec {
  trait mocks {
    val outQueue: mutable.Queue[String] = mutable.Queue.empty

    val controller: NonInteractiveController[Interpreter] = new NonInteractiveController {
      def win: Interpreter[Unit] = for {
        GameState(currentWord, _, _, _, _, _) <- Stateful[Interpreter, GameState].get
      } yield outQueue.enqueue(s"$currentWord win")

      def lose: Interpreter[Unit] = for {
        GameState(currentWord, _, _, _, _, _) <- Stateful[Interpreter, GameState].get
      } yield outQueue.enqueue(s"$currentWord lose")

      def wrongInput: Interpreter[Unit] = Applicative[Interpreter].pure(outQueue.enqueue("wrong input"))
    }
  }

  def test(guessedWord: String, inputLetters: String, expectedOutput: String): (Assertion, Assertion) = {
    val mocks = new mocks {}

    NonInteractiveSession(
      mocks.controller,
      GameEngine()
    ).start(inputLetters.toList).run(GameState.of(guessedWord)).value.void.unsafeRunSync()

    (assert(mocks.outQueue.head == expectedOutput), assert(mocks.outQueue.size == 1))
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

//  it should "Пустые строки (допустимые по условию)" in {
//    hangmanTest("", "") shouldBe Right(";POS")
//  }

  it should "Бросает исключение, если вводится невалидный символ" in test(
    guessedWord = "короткое",
    inputLetters = "длиное/слово",
    expectedOutput = "wrong input"
  )
}
