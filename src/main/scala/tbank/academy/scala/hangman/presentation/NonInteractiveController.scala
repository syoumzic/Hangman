package tbank.academy.scala.hangman.presentation

import cats.effect.IO
import cats.effect.std.Console
import cats.implicits.*
import cats.mtl.Stateful
import tbank.academy.scala.hangman.Interpreter
import tbank.academy.scala.hangman.domain.service.GameState

trait NonInteractiveController[F[_]] {
  def win: F[Unit]

  def lose: F[Unit]

  def wrongInput: F[Unit]
}

object NonInteractiveController {
  def build: IO[NonInteractiveController[Interpreter]] = NonInteractiveControllerImpl().pure
}

case class NonInteractiveControllerImpl()(using S: Stateful[Interpreter, GameState], C: Console[Interpreter])
  extends NonInteractiveController[Interpreter] {
  def lose: Interpreter[Unit] = for {
    GameState(currentWord, _, _, _, _, _) <- S.get
    _                                     <- C.println(s"$currentWord;NEG")
  } yield ()

  def win: Interpreter[Unit] = for {
    GameState(currentWord, _, _, _, _, _) <- S.get
    _                                     <- C.println(s"$currentWord;POS")
  } yield ()

  def wrongInput: Interpreter[Unit] = C.println("wrong input")
}
