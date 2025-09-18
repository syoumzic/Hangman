package tbank.academy.scala.hangman.data.repository

import cats.Applicative

object InMemoryWordRepository {
  def build[F[_]: Applicative]: F[WordRepository[F]] = Applicative[F].pure(new InMemoryWordRepository[F])
}

private class InMemoryWordRepository[F[_]] extends WordRepository[F] {
  def findAll: F[List[String]] = ???
}
