package tbank.academy.scala.hangman.domain.service

import cats.effect.IO
import cats.mtl.Stateful
import tbank.academy.scala.hangman.Interpreter

import scala.util.matching.Regex
import cats.implicits.*
import cats.mtl.Handle
import tbank.academy.scala.hangman.domain.entity.{GameError, InvalidInput, NonEmptyListOps}

case class GameState(
    currentWord: String,
    guessedWord: String,
    hint: String,
    failedLetters: Set[Char] = Set(),
    correctLetters: Set[Char] = Set(),
    failureCapacity: Int
) {
  def failures: Int   = failedLetters.size
  def isWin: Boolean  = currentWord == guessedWord
  def isLose: Boolean = failures >= failureCapacity
}

object GameState {
  def of(guessedWord: String): GameState = {
    GameState(
      currentWord = guessedWord.toList.as('*').mkString,
      guessedWord = guessedWord,
      hint = "",
      failureCapacity = 7
    )
  }

  def of(config: GameConfig): GameState = {
    val guessedWord = config.category.words.randomOne
    GameState(
      currentWord = guessedWord.word.toList.as('*').mkString,
      guessedWord = guessedWord.word,
      hint = guessedWord.hint,
      failureCapacity = config.difficult.failedCapacity
    )
  }
}

object GameEngine {
  def build(using R: Handle[Interpreter, GameError]): IO[GameEngine] = GameEngine().pure
}

case class GameEngine()(using R: Handle[Interpreter, GameError]) {
  private val acceptLetterRegex: Regex = "^([а-яА-Я])$".r

  def update(input: String): Interpreter[Unit] = for {
    letter <- parseInput(input)
    _      <- modify(letter)
  } yield ()

  private def modify(letter: Char)(using S: Stateful[Interpreter, GameState]): Interpreter[Unit] = S.modify {
    case state @ GameState(currentWord, guessedWord, _, failedLetters, correctLetters, _) =>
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

  private def parseInput(input: String): Interpreter[Char] = {
    input.strip.toLowerCase match {
      case acceptLetterRegex(input) => input.head.pure
      case _                        => R.raise(InvalidInput)
    }
  }
}
