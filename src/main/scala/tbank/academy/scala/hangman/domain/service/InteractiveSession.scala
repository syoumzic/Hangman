package tbank.academy.scala.hangman.domain.service

import cats.Monad
import cats.effect.IO
import cats.implicits.*
import cats.mtl.{Handle, Stateful}
import tbank.academy.scala.hangman.Interpreter
import tbank.academy.scala.hangman.domain.entity.{DomainError, InvalidInput}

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

object InteractiveSession {
  def build(controller: InteractiveController[Interpreter], gameEngine: GameEngine)(
      using
      M: Monad[Interpreter],
      S: Stateful[Interpreter, GameState],
      H: Handle[Interpreter, DomainError],
  ): IO[InteractiveSession] = InteractiveSession(controller, gameEngine).pure
}

case class InteractiveSession(controller: InteractiveController[Interpreter], gameSession: GameEngine)(using
    M: Monad[Interpreter],
    S: Stateful[Interpreter, GameState],
    H: Handle[Interpreter, DomainError],
) {
  private val maxFailedCapacity = 7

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
    input <- controller.nextInput
    _     <- gameSession.update(input)
  } yield ()
}
