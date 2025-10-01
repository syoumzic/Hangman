package tbank.academy.scala.hangman.domain.service

import cats.effect.IO
import cats.effect.std.Console
import cats.implicits.*
import cats.mtl.Stateful
import tbank.academy.scala.hangman.Interpreter
import tbank.academy.scala.hangman.data.repository.GallowsRepository

type GallowsFrame = String

object InteractiveGameController {
  def build(gallowsRepository: GallowsRepository)(using
      C: Console[Interpreter],
      S: Stateful[Interpreter, GameState]
  ): IO[InteractiveGameController] =
    InteractiveGameController(gallowsRepository.findAllFrames).pure
}

case class InteractiveGameController(frames: List[GallowsFrame])(using
    C: Console[Interpreter],
    S: Stateful[Interpreter, GameState]
) extends GameController[Interpreter] {
  def nextInput: Interpreter[String] = C.readLine

  def wrongInput: Interpreter[Unit] = updateInterface("Wrong input")

  def showProgress: Interpreter[Unit] = updateInterface()

  def win: Interpreter[Unit] = closeInterface("congratulations, you win!")

  def lose: Interpreter[Unit] = closeInterface("you lose(")

  private def updateInterface(message: String = ""): Interpreter[Unit] =
    for {
      state @ GameState(currentWord, _, incorrectLetters, correctLetters) <- S.get
      _                                                                   <- C.println(frames(state.failed))
      _ <- C.println(s"Слово: ${currentWord.mkString(" ")}")
      _ <- C.println(s"Неправильные символы: ${incorrectLetters.mkString(", ")} (осталось ${7 - state.failed} попыток")
      _ <- C.println(message)
      _ <- C.print("Введите букву: ")
    } yield ()

  private def closeInterface(message: String): Interpreter[Unit] =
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
