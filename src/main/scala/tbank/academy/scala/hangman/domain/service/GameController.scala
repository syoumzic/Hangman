package tbank.academy.scala.hangman.domain.service

import cats.Applicative

object GameController {
  def build[F[_]: Applicative]: F[GameController[F]] = Applicative[F].pure(new GameController[F])
}

class GameController[F[_]] {
  def nextInput: F[String] = ???
  def wrongInput: F[Unit]  = ???
}
