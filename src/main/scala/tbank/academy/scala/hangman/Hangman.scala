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
  override def run(args: List[String]): IO[ExitCode] = interactiveGame.as(ExitCode.Success)

  private def interactiveGame: IO[Unit] = for {
    wordRepository    <- InMemoryWordRepository.build
    gallowsRepository <- InMemoryGallowsRepository.build
    controller        <- InteractiveGameController.build(gallowsRepository)
    gameSession       <- GameSession.build(controller)
    words        = wordRepository.findAll
    initialState = GameState.of(words.randomOne)
    _ <- gameSession.start.run(initialState).value
  } yield ()
}
