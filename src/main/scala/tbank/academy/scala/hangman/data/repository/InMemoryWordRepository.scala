package tbank.academy.scala.hangman.data.repository

import cats.data.NonEmptyList
import cats.effect.IO
import cats.implicits.*

object InMemoryWordRepository {
  def build: IO[WordRepository] = InMemoryWordRepository().pure
}

case class InMemoryWordRepository() extends WordRepository {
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

  def findAll: NonEmptyList[String] = words
}
