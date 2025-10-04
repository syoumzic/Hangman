package tbank.academy.scala.hangman.domain.entity

import cats.data.NonEmptyList
import scala.util.Random

implicit class NonEmptyListOps[T](private val nonEmptyList: NonEmptyList[T]) extends AnyVal {
  def randomOne: T = nonEmptyList.toList(Random.nextInt(nonEmptyList.length))
}
