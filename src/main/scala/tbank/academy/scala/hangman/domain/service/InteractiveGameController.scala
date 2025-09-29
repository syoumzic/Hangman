package tbank.academy.scala.hangman.domain.service

import cats.Monad
import cats.effect.std.Console
import cats.implicits.*
import cats.mtl.Stateful
import tbank.academy.scala.hangman.data.repository.GallowsRepository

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
  def nextInput: F[String] = C.readLine

  def wrongInput: F[Unit] = updateInterface("Wrong input")

  def showProgress: F[Unit] = updateInterface()

  def win: F[Unit] = closeInterface("congratulations, you win!")

  def lose: F[Unit] = closeInterface("you lose(")

  private def updateInterface(message: String = ""): F[Unit] =
    for {
      state @ GameState(currentWord, _, incorrectLetters, correctLetters) <- S.get
      _                                                                   <- C.println(frames(state.failed))
      _ <- C.println(s"Слово: ${currentWord.mkString(" ")}")
      _ <- C.println(s"Неправильные символы: ${incorrectLetters.mkString(", ")} (осталось ${7 - state.failed} попыток")
      _ <- C.println(message)
      _ <- C.print("Введите букву: ")
    } yield ()

  private def closeInterface(message: String): F[Unit] =
    for {
      state @ GameState(currentWord, _, incorrectLetters, correctLetters) <- S.get
      _                                                                   <- C.println(frames(state.failed))
      _ <- C.println(s"Слово: ${currentWord.mkString(" ")}")
      _ <- C.println(s"Неправильные символы: ${incorrectLetters.mkString(", ")}")
      _ <- C.println(message)
      _ <- C.println("Нажмите enter для завершения")
      _ <- C.readLine
    } yield ()
}
