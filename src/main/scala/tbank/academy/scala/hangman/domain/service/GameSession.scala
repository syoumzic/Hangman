package tbank.academy.scala.hangman.domain.service

import cats.Monad
import cats.implicits.*
import cats.mtl.{Handle, Stateful}
import tbank.academy.scala.hangman.domain.entity.{DomainError, InvalidInput}

case class GameState(currentWord: String, guessedWord: String, failed: Int)

object GameState {
  def of(guessedWord: String): GameState = {
    GameState(guessedWord.map(_ => '*'), guessedWord, 0)
  }
}

object GameSession {
  def build[F[_]](controller: GameController[F])(
      using
      M: Monad[F],
      S: Stateful[F, GameState],
      H: Handle[F, DomainError],
  ): F[GameSession[F]] = GameSession[F](controller).pure
}

case class GameSession[F[_]](controller: GameController[F])(
    using
    M: Monad[F],
    S: Stateful[F, GameState],
    H: Handle[F, DomainError],
) {
  private val maxFailedCapacity = 7
  private val acceptLetterRegex = "^([а-яА-Я])$".r

  def start: F[Unit] = controller.showProgress >> loop

  private def loop: F[Unit] = for {
    result <- H.attempt(iteration)
    _      <- result match {
      case Right(_) => S.get.flatMap {
          case GameState(currentWord, guessedWord, _) if currentWord == guessedWord       => controller.win
          case GameState(currentWord, guessedWord, failed) if failed >= maxFailedCapacity => controller.lose
          case _ => controller.showProgress >> loop
        }
      case Left(InvalidInput) => controller.wrongInput >> loop
    }
  } yield ()

  private def iteration: F[Unit] = for {
    input  <- controller.nextInput
    letter <- parseInput(input)
    _      <- S.modify {
      case state @ GameState(currentWord, guessedWord, failed) =>
        val newWord   = currentWord.zip(guessedWord).map((c, g) => if (c == '*' && letter == g) letter else c).mkString
        val newFailed = if (newWord == currentWord) failed + 1 else failed
        state.copy(currentWord = newWord, failed = newFailed)
    }
  } yield ()

  private def parseInput(input: String): F[Char] = {
    input match {
      case acceptLetterRegex(input) => input.head.pure
      case _                        => H.raise(InvalidInput)
    }
  }
}
