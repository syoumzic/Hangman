package tbank.academy.scala.hangman

import cats.data.{EitherT, StateT}
import cats.effect.{ExitCode, IO, IOApp}
import cats.mtl.Handle
import tbank.academy.scala.hangman.data.repository.{InMemoryGallowsRepository, InMemoryWordRepository}
import tbank.academy.scala.hangman.domain.entity.{DomainError, NonEmptyListOps}
import tbank.academy.scala.hangman.domain.service.{
  GameEngine,
  GameState,
  InteractiveController,
  InteractiveSession,
  NonInteractiveController,
  NonInteractiveSession
}

type Interpreter[A] = StateT[IOEither, GameState, A]
type IOEither[A]    = EitherT[IO, DomainError, A]

object Hangman extends IOApp {
  override def run(args: List[String]): IO[ExitCode] = for {
    _ <- args match {
        case guessedWord :: inputLetters :: Nil => noninteractiveGame(guessedWord, inputLetters)
        case _ => interactiveGame
    }
  } yield ExitCode.Success

  private def interactiveGame: IO[Unit] = for {
    wordRepository    <- InMemoryWordRepository.build
    gallowsRepository <- InMemoryGallowsRepository.build
    controller        <- InteractiveController.build(gallowsRepository)
    gameEngine        <- GameEngine.build
    gameSession       <- InteractiveSession.build(controller, gameEngine)
    words        = wordRepository.findAll
    initialState = GameState.of(words.randomOne)
    _ <- gameSession.start.run(initialState).value
  } yield ()

  private def noninteractiveGame(guessedWord: String, inputLetters: String): IO[Unit] = for {
    gameEngine  <- GameEngine.build
    controller  <- NonInteractiveController.build
    gameSession <- NonInteractiveSession.build(controller, gameEngine)
    initialState = GameState.of(guessedWord)
    _ <- gameSession.start(inputLetters.toList).run(initialState).value
  } yield ()
}
