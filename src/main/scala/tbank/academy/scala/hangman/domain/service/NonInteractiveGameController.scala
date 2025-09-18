package tbank.academy.scala.hangman.domain.service

import cats.Applicative
import cats.effect.std.Console

import scala.collection.mutable
import scala.util.Try

object NonInteractiveGameController {
  def build[F[_]: Applicative: Console](letterQueue: mutable.Queue[Char]): F[NonInteractiveGameController[F]] = Applicative[F].pure(NonInteractiveGameController[F](letterQueue))
}

case class NonInteractiveGameController[F[_]: Applicative: Console](letterQueue: mutable.Queue[Char]) extends GameController[F] {

    override val IGiveUp: String = ""

    override def nextInput: F[Option[String]] = Applicative[F].pure(Try(letterQueue.dequeue()).toOption.map(_.toString)) 

    override def wrongInput: F[Unit] = Applicative[F].unit

    override def updateCurrentWord(currentWord: String): F[Unit] = Applicative[F].unit

    override def incorrectLetter(gallowsState: Int): F[Unit] = Applicative[F].unit

    override def win(guessedWord: String): F[Unit] = Console[F].println(s"$guessedWord:POS")

    override def lose(currentWord: String, guessedWord: String): F[Unit] = Console[F].println(s"$currentWord:NEG")

    override def giveUp(guessedWord: String): F[Unit] = Applicative[F].unit
}
