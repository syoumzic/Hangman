package tbank.academy.scala.hangman.domain.service

import cats.Monad
import cats.effect.IO
import cats.implicits.*
import cats.mtl.{Handle, Stateful}
import tbank.academy.scala.hangman.Interpreter
import tbank.academy.scala.hangman.domain.entity.{DomainError, InvalidInput}

import scala.util.matching.Regex

case class GameState(
    currentWord: String,
    guessedWord: String,
    failedLetters: Set[Char] = Set(),
    correctLetters: Set[Char] = Set()
) {
  def failed: Int = failedLetters.size
}

object GameState {
  def of(guessedWord: String): GameState = {
    GameState(guessedWord.toList.as('*').mkString, guessedWord)
  }
}

object GameSession {
  def build(controller: GameController[Interpreter])(
      using
      M: Monad[Interpreter],
      S: Stateful[Interpreter, GameState],
      H: Handle[Interpreter, DomainError],
  ): IO[GameSession] = GameSession(controller).pure
}

case class GameSession(controller: GameController[Interpreter])(
    using
    M: Monad[Interpreter],
    S: Stateful[Interpreter, GameState],
    H: Handle[Interpreter, DomainError],
) {
  private val maxFailedCapacity        = 7
  private val acceptLetterRegex: Regex = "^([а-яА-Я])$".r

  def start: Interpreter[Unit] = controller.showProgress >> loop

  private def loop: Interpreter[Unit] = for {
    result <- H.attempt(iteration)
    _      <- result match {
      case Right(_) => S.get.flatMap {
          case GameState(currentWord, guessedWord, _, _) if currentWord == guessedWord => controller.win
          case state @ GameState(currentWord, guessedWord, failedLetters, _) if state.failed >= maxFailedCapacity =>
            controller.lose
          case _ => controller.showProgress >> loop
        }
      case Left(InvalidInput) => controller.wrongInput >> loop
    }
  } yield ()

  private def iteration: Interpreter[Unit] = for {
    input  <- controller.nextInput.map(_.strip.toLowerCase)
    letter <- parseInput(input)
    _      <- S.modify {
      case state @ GameState(currentWord, guessedWord, failedLetters, correctLetters) =>
        if (failedLetters.contains(letter) || correctLetters.contains(letter)) {
          state
        } else {
          val newWord = currentWord.zip(guessedWord).map((c, g) => if (c == '*' && letter == g) letter else c).mkString
          if (newWord == currentWord) {
            state.copy(currentWord = newWord, failedLetters = failedLetters + letter)
          } else {
            state.copy(currentWord = newWord, correctLetters = correctLetters + letter)
          }
        }
    }
  } yield ()

  private def parseInput(input: String): Interpreter[Char] = {
    input match {
      case acceptLetterRegex(input) => input.head.pure
      case _                        => H.raise(InvalidInput)
    }
  }
}
