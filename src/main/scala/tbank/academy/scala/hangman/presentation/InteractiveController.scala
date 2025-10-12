package tbank.academy.scala.hangman.presentation

import cats.effect.IO
import cats.effect.std.Console
import cats.implicits.*
import cats.mtl.Stateful
import tbank.academy.scala.hangman.Interpreter
import tbank.academy.scala.hangman.domain.service.GameState
import tbank.academy.scala.hangman.repository.GallowsRepository

type GallowsFrame = String

trait InteractiveController[F[_]] {
  def nextInput: F[String]

  def wrongInput: F[Unit]

  def showProgress: F[Unit]

  def win: F[Unit]

  def lose: F[Unit]
}

object InteractiveController {
  def build(gallowsRepository: GallowsRepository)(using
      C: Console[Interpreter],
      S: Stateful[Interpreter, GameState]
  ): IO[InteractiveController[Interpreter]] =
    InteractiveControllerImpl(gallowsRepository.findAllFrames).pure
}

case class InteractiveControllerImpl(frames: List[GallowsFrame])(using
    C: Console[Interpreter],
    S: Stateful[Interpreter, GameState]
) extends InteractiveController[Interpreter] {
  def nextInput: Interpreter[String] = C.readLine

  def wrongInput: Interpreter[Unit] = updateInterface("Неправильный ввод")

  def showProgress: Interpreter[Unit] = updateInterface()

  def win: Interpreter[Unit] = closeInterface("Победа!")

  def lose: Interpreter[Unit] = closeInterface("Вы проиграли")

  private def updateInterface(message: String = ""): Interpreter[Unit] =
    for {
      index                                                                         <- gallowsIndex
      state @ GameState(currentWord, _, hint, incorrectLetters, _, failureCapacity) <- S.get
      _                                                                             <- C.println(frames(index))
      _ <- C.println(s"Слово: ${currentWord.mkString(" ")}")
      _ <- C.println(
        s"Неправильные символы: ${incorrectLetters.mkString(", ")} (осталось попыток ${failureCapacity - state.failures})"
      )
      _ <- if (index >= frames.length / 3) C.println(s"Подсказка: $hint") else C.println("")
      _ <- C.println(message)
      _ <- C.print("Введите букву: ")
    } yield ()

  private def closeInterface(message: String): Interpreter[Unit] =
    for {
      index                                                           <- gallowsIndex
      state @ GameState(currentWord, _, hint, incorrectLetters, _, _) <- S.get
      _                                                               <- C.println(frames(index))
      _ <- C.println(s"Слово: ${currentWord.mkString(" ")}")
      _ <- C.println(s"Неправильные символы: ${incorrectLetters.mkString(", ")}")
      _ <- if (index >= frames.length / 3) C.println(s"Подсказка: $hint") else C.println("")
      _ <- C.println(message)
      _ <- C.println("Нажмите enter для завершения")
      _ <- C.readLine
    } yield ()

  private def gallowsIndex: Interpreter[Int] = for {
    state @ GameState(_, _, _, _, _, failureCapacity) <- S.get
  } yield (frames.length - 1) * state.failures / failureCapacity
}
