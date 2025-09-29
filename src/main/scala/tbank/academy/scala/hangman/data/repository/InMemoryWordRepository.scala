package tbank.academy.scala.hangman.data.repository

import cats.Applicative
import cats.data.NonEmptyList
import cats.implicits.*

object InMemoryWordRepository {
  def build[F[_]](using A: Applicative[F]): F[WordRepository[F]] = InMemoryWordRepository[F]().pure
}

case class InMemoryWordRepository[F[_]]()(using A: Applicative[F]) extends WordRepository[F] {
  private val words: NonEmptyList[String] = NonEmptyList(
    "пух",
    List(
      "мух",
      "лук",
      "мак",
      "стук",
      "друг"
    )
  )

  def findAll: F[NonEmptyList[String]] = words.pure
}
