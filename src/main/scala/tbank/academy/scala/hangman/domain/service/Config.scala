package tbank.academy.scala.hangman.domain.service

import cats.data.NonEmptyList
import cats.effect.IO
import cats.effect.std.Console
import cats.implicits.*
import tbank.academy.scala.hangman.domain.entity.ArrayOps

sealed trait Named {
  val name: String
}

enum Difficulty(override val name: String, val failureCapacity: Int) extends Named {
  case Easy       extends Difficulty("просто", 14)
  case Medium     extends Difficulty("средне", 7)
  case Impossible extends Difficulty("невозможно", 1)
}

enum Category(override val name: String, val words: NonEmptyList[String]) extends Named {
  case Counties extends Category(
      "страны",
      NonEmptyList(
        "россия",
        List(
          "беларусь",
          "казахстан",
          "польша",
          "америка",
          "индия",
          "япония",
          "китай",
          "испания",
          "франция",
          "португалия",
          "германия",
          "финляндия"
        )
      )
    )

  case Vegetables extends Category(
      "овощи",
      NonEmptyList(
        "картошка",
        List(
          "морковь",
          "лук",
          "чеснок",
          "редис",
        )
      )
    )

  case ProgrammingLanguages extends Category("языки программирования", NonEmptyList("скала", List()))
}

case class Config(difficult: Difficulty, category: Category)

object ConfigSelector {
  def build: IO[ConfigSelector] = ConfigSelector().pure
}

case class ConfigSelector()(using C: Console[IO]) {
  def select: IO[Config] = for {
    difficulty <- ask("выберите сложность", Difficulty.values)
    category   <- ask("выберите категорию", Category.values)
  } yield Config(difficulty, category)

  private def ask[T <: Named](message: String, values: Array[T]): IO[T] = for {
    _      <- C.print(s"$message (${values.map(_.name).mkString(", ")}): ")
    input  <- C.readLine
    result <- input match {
      case input if input.isEmpty =>
        values.randomOneOption match {
          case Some(value) => C.println(s"выбран: ${value.name}") >> value.pure[IO]
          case None        => IO.raiseError(new IllegalArgumentException)
        }
      case input => values.find(_.name == input) match {
          case Some(value) => value.pure[IO]
          case None        => ask(message, values)
        }
    }
  } yield result
}
