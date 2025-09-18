package tbank.academy.scala.hangman.domain.service

import cats.{Applicative, Monad}
import cats.effect.std.Console
import cats.syntax.all.*
import tbank.academy.scala.hangman.data.repository.WordRepository
import tbank.academy.scala.hangman.domain.entity.ListOps

import scala.util.Random


object GameStarter {
  def build[F[_]: Monad: Console](controller: GameController[F], repository: WordRepository[F]): F[GameStarter[F]] =
    Applicative[F].pure(GameStarter[F](controller, repository))
}

private case class GameStarter[F[_]: Monad](controller: GameController[F], repository: WordRepository[F]) {
  def run: F[Unit] = for {
    words <- repository.findAll
    guessedWord = words.randomOne
    gameSession <- GameSession.build[F](controller)
    _ <- gameSession.play(guessedWord)
  } yield()
}
