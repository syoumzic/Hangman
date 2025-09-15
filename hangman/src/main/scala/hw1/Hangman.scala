package hw1

import cats.effect.{IOApp, IO}
import cats.effect.std.Console

import hw1.data.repository.WordRepository
import hw1.domain.service.*

object Hangman extends IOApp.Simple {
  val run: IO[Unit] = for{
		repository <- WordRepository.build[IO]
		controller <- GameController.build[IO]
		game <- Game.build[IO](controller)
		_ <- game.play
	} yield ()
}

