package tbank.academy.scala.hangman.domain.service

import cats.data.NonEmptyList
import cats.effect.IO
import cats.effect.std.Console
import cats.implicits.*
import tbank.academy.scala.hangman.domain.entity.ArrayOps

sealed trait Named {
  val name: String
}

case class GuessedWord(word: String, hint: String)

enum Difficulty(override val name: String, val failureCapacity: Int) extends Named {
  case Easy       extends Difficulty("просто", 14)
  case Medium     extends Difficulty("средне", 7)
  case Impossible extends Difficulty("невозможно", 1)
}

enum Category(override val name: String, val words: NonEmptyList[GuessedWord]) extends Named {
  case Counties extends Category(
      "страны",
      NonEmptyList(
        GuessedWord("россия", "Страна СНГ"),
        List(
          GuessedWord("беларусь", "Страна СНГ"),
          GuessedWord("казахстан", "Страна СНГ"),
          GuessedWord("польша", "Где-то в Европе"),
          GuessedWord("америка", "Где-то не в Европе"),
          GuessedWord("индия", "Большая страна"),
          GuessedWord("япония", "Где-то в Азии"),
          GuessedWord("китай", "Где-то в Азии"),
          GuessedWord("испания", "Где-то в Европе"),
          GuessedWord("франция", "Где-то в Европе"),
          GuessedWord("португалия", "Где-то в Европе"),
          GuessedWord("германия", "Где-то в Европе"),
          GuessedWord("финляндия", "Где-то в Европе"),
        )
      )
    )

  case Vegetables extends Category(
      "овощи",
      NonEmptyList(
        GuessedWord("картошка", "Может быть приготовлена на гарнир"),
        List(
          GuessedWord("морковь", "Добавляют к мясу"),
          GuessedWord("лук", "Добавляют к мясу"),
          GuessedWord("чеснок", "Может являться специей"),
          GuessedWord("редис", "Может являться специей")
        )
      )
    )

  case ProgrammingLanguages
    extends Category("языки программирования", NonEmptyList(GuessedWord("скала", "На чём написан проект?"), List()))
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
          case Some(value) => C.println(s"выбрано: ${value.name}") >> value.pure[IO]
          case None        => IO.raiseError(new IllegalArgumentException)
        }
      case input => values.find(_.name == input) match {
          case Some(value) => value.pure[IO]
          case None        => ask(message, values)
        }
    }
  } yield result
}
