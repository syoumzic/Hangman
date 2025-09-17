package tbank.academy.scala.hangman.data.repository

import cats.Applicative

object WordRepository {
  def build[F[_]: Applicative]: F[WordRepository[F]] = Applicative[F].pure(new WordRepository[F])
}

class WordRepository[F[_]] {}
