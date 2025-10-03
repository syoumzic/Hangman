package tbank.academy.scala.hangman.domain.service

import cats.Monad
import cats.effect.IO
import cats.implicits.*
import cats.mtl.{Handle, Stateful}
import tbank.academy.scala.hangman.Interpreter
import tbank.academy.scala.hangman.domain.entity.{GameError, InvalidInput}
import tbank.academy.scala.hangman.presentation.InteractiveController

object InteractiveSession {
  def build(controller: InteractiveController[Interpreter], gameEngine: GameEngine)(
      using
      M: Monad[Interpreter],
      S: Stateful[Interpreter, GameState],
      H: Handle[Interpreter, GameError],
  ): IO[InteractiveSession] = InteractiveSession(controller, gameEngine).pure
}

case class InteractiveSession(controller: InteractiveController[Interpreter], gameSession: GameEngine)(using
    M: Monad[Interpreter],
    S: Stateful[Interpreter, GameState],
    H: Handle[Interpreter, GameError],
) {

  def start: Interpreter[Unit] = controller.showProgress >> loop

  private def loop: Interpreter[Unit] = for {
    result <- H.attempt(iteration)
    _      <- result match {
      case Right(_) => S.get.flatMap {
          case state if state.isWin  => controller.win
          case state if state.isLose => controller.lose
          case _                     => controller.showProgress >> loop
        }
      case Left(InvalidInput) => controller.wrongInput >> loop
    }
  } yield ()

  private def iteration: Interpreter[Unit] = for {
    input <- controller.nextInput
    _     <- gameSession.update(input)
  } yield ()
}
