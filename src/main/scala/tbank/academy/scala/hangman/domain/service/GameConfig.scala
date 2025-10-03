package tbank.academy.scala.hangman.domain.service

import cats.data.NonEmptyList
import cats.effect.IO
import cats.effect.std.Console
import cats.implicits.*
import io.circe.config.parser
import io.circe.generic.auto.*
import tbank.academy.scala.hangman.domain.entity.{ConfigError, NonEmptyListOps}

case class GuessedWord(word: String, hint: String)

sealed trait Named {
  val name: String
}

case class Category(override val name: String, words: NonEmptyList[GuessedWord]) extends Named

case class Difficulty(override val name: String, failedCapacity: Int) extends Named

case class ApplicationConfig(difficulties: NonEmptyList[Difficulty], categories: NonEmptyList[Category])

case class GameConfig(difficult: Difficulty, category: Category)

object ConfigSelector {
  def build: IO[ConfigSelector] = {
    parser.decode[ApplicationConfig]() match {
      case Right(config) => ConfigSelector(config).pure
      case Left(error)   => IO.raiseError(ConfigError(error))
    }
  }
}

case class ConfigSelector(config: ApplicationConfig)(using C: Console[IO]) {
  def select: IO[GameConfig] = for {
    difficulty <- ask("выберите сложность", config.difficulties)
    category   <- ask("выберите категорию", config.categories)
  } yield GameConfig(difficulty, category)

  private def ask[T <: Named](message: String, values: NonEmptyList[T]): IO[T] = for {
    _      <- C.print(s"$message (${values.map(_.name).toList.mkString(", ")}): ")
    input  <- C.readLine
    result <- input match {
      case input if input.isEmpty =>
        values.randomOne match {
          case randomValue => C.println(s"выбрано: ${randomValue.name}") >> randomValue.pure[IO]
        }
      case input => values.find(_.name == input) match {
          case Some(value) => value.pure[IO]
          case None        => ask(message, values)
        }
    }
  } yield result
}
