package tbank.academy.scala.hangman.domain.service

import cats.Applicative
import cats.effect.IO
import cats.implicits.*
import cats.mtl.{Handle, Stateful}
import tbank.academy.scala.hangman.Interpreter
import tbank.academy.scala.hangman.domain.entity.{GameError, InvalidInput}
import tbank.academy.scala.hangman.presentation.NonInteractiveController

object NonInteractiveSession {
  def build(controller: NonInteractiveController[Interpreter], gameEngine: GameEngine): IO[NonInteractiveSession] =
    NonInteractiveSession(controller, gameEngine).pure
}

case class NonInteractiveSession(controller: NonInteractiveController[Interpreter], gameEngine: GameEngine)(using
    A: Applicative[Interpreter],
    S: Stateful[Interpreter, GameState],
    H: Handle[Interpreter, GameError]
) {
  def start(input: List[Char]): Interpreter[Unit] = for {
    result <- H.attempt(iteration(input))
    state  <- S.get
    _      <- result match {
      case Right(tail) => state match {
          case state if state.isWin  => controller.win
          case state if state.isLose => controller.lose
          case _ if tail.nonEmpty    => start(tail)
          case _                     => controller.lose
        }
      case Left(InvalidInput) => controller.wrongInput
    }
  } yield ()

  def iteration(input: List[Char]): Interpreter[List[Char]] = input match {
    case head :: tail => gameEngine.update(head.toString) >> tail.pure
    case Nil          => Nil.pure
  }
}
