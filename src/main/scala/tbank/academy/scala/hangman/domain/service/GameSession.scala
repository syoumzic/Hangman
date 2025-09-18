package tbank.academy.scala.hangman.domain.service

import cats.Applicative

object GameSession {
    def build[F[_]: Applicative](controller: GameController[F]): F[GameSession[F]] = Applicative[F].pure(GameSession[F](controller))
}

case class GameSession[F[_]](controller: GameController[F]) {
    def play(guessedWord: String, failedCapacity: Int = 5): F[Unit] =
}
