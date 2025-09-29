package tbank.academy.scala.hangman

import cats.data.{EitherT, StateT}
import cats.effect.{ExitCode, IO, IOApp}
import cats.mtl.Handle
import tbank.academy.scala.hangman.data.repository.{InMemoryGallowsRepository, InMemoryWordRepository}
import tbank.academy.scala.hangman.domain.entity.{DomainError, NonEmptyListOps}
import tbank.academy.scala.hangman.domain.service.{GameSession, GameState, InteractiveGameController}

type Interpreter[A] = StateT[IOEither, GameState, A]
type IOEither[A]    = EitherT[IO, DomainError, A]

object Hangman extends IOApp {
  override def run(args: List[String]): IO[ExitCode] = {
    for {
      wordRepository <- InMemoryWordRepository.build[IO]
      words          <- wordRepository.findAll
      initialState = GameState.of(words.randomOne)
      _ <- game.run(initialState).value
    } yield ExitCode.Success
  }

  private val game: Interpreter[Unit] = for {
    gallowsRepository <- InMemoryGallowsRepository.build[Interpreter]
    controller        <- InteractiveGameController.build[Interpreter](gallowsRepository)
    gameSession       <- GameSession.build[Interpreter](controller)
    _                 <- gameSession.start
  } yield ()
}
