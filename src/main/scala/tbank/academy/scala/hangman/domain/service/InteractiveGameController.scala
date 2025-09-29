package tbank.academy.scala.hangman.domain.service

import cats.Monad
import cats.effect.std.Console
import cats.implicits.*
import cats.mtl.Stateful
import tbank.academy.scala.hangman.data.repository.GallowsRepository
import tbank.academy.scala.hangman.domain.entity.StringOps

type GallowsFrame = String

object InteractiveGameController {
  def build[F[_]](gallowsRepository: GallowsRepository[F])(using
      M: Monad[F],
      C: Console[F],
      S: Stateful[F, GameState]
  ): F[InteractiveGameController[F]] =
    gallowsRepository.findAllFrames.map(InteractiveGameController[F](_))
}

case class InteractiveGameController[F[_]](frames: List[GallowsFrame])(using
    C: Console[F],
    M: Monad[F],
    S: Stateful[F, GameState]
) extends GameController[F] {
  def nextInput: F[String] = C.readLine.map(_.strip)

  def wrongInput: F[Unit] = updateInterface("Wrong input")

  def showProgress: F[Unit] = updateInterface()

  def win: F[Unit] = closeInterface("congratulations, you win!")

  def lose: F[Unit] = closeInterface(s"you lose(")

  private def updateInterface(message: String = ""): F[Unit] =
    for {
      GameState(currentWord, _, failed) <- S.get
      _                                 <- C.println(frames(failed))
      _                                 <- C.println(s"Word: ${currentWord.spacedOut}")
      _                                 <- C.println(message)
      _                                 <- C.print("Enter letter: ")
    } yield ()

  private def closeInterface(message: String): F[Unit] =
    for {
      GameState(currentWord, _, failed) <- S.get
      _                                 <- C.println(frames(failed))
      _                                 <- C.println(s"Word: ${currentWord.spacedOut}")
      _                                 <- C.println(message)
      _                                 <- C.println("Press enter to close")
      _                                 <- C.readLine
    } yield ()
}
