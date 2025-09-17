package tbank.academy.scala.hangman.domain.service

import cats.Applicative
import cats.effect.std.Console

import scala.util.Random

object Game {
  def build[F[_]: Applicative: Console](controller: GameController[?]): F[Game[F]] =
    Applicative[F].pure(new Game[F](controller))
}

class Game[F[_]: Console](val controller: GameController[?]) {
  def play: F[Unit] =
    Console[F].println(s"game started")
}
