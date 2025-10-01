package tbank.academy.scala.hangman.domain.service

import cats.Applicative
import cats.effect.IO
import cats.implicits.*
import cats.mtl.Stateful
import tbank.academy.scala.hangman.Interpreter

object NonInteractiveSession {
  def build(controller: NonInteractiveController[Interpreter], gameEngine: GameEngine): IO[NonInteractiveSession] =
    NonInteractiveSession(controller, gameEngine).pure
}

case class NonInteractiveSession(controller: NonInteractiveController[Interpreter], gameEngine: GameEngine)(using
    A: Applicative[Interpreter],
    S: Stateful[Interpreter, GameState],
) {
  def start(input: List[Char]): Interpreter[Unit] = for {
    _                                         <- loop(input)
    GameState(currentWord, guessedWord, _, _) <- S.get
    _                                         <- if (currentWord == guessedWord) controller.win else controller.lose
  } yield ()

  def loop(input: List[Char]): Interpreter[Unit] = input match {
    case head :: tail => gameEngine.update(head.toString) >> loop(tail)
    case Nil          => A.pure(())
  }
}
