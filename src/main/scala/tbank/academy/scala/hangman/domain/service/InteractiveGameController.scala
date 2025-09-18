package tbank.academy.scala.hangman.domain.service

import cats.Applicative

object InteractiveGameController {
  def build[F[_]: Applicative]: F[InteractiveGameController[F]] = Applicative[F].pure(InteractiveGameController[F]())
}

case class InteractiveGameController[F[_]]() extends GameController[F] {

    override val IGiveUp: String = "сдаюсь"

    override def nextInput: F[Option[String]] = ???

    override def wrongInput: F[Unit] = ???

    override def updateCurrentWord(currentWord: String): F[Unit] = ???

    override def incorrectLetter(gallowsState: Int): F[Unit] = ???

    override def win(guessedWord: String): F[Unit] = ???

    override def lose(currentWord: String, guessedWord: String): F[Unit] = ???

    override def giveUp(guessedWord: String): F[Unit] = ???
}
