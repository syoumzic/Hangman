package tbank.academy.scala.hangman.domain.entity

import scala.util.Random

implicit class ListOps[T](val list: List[T]) extends AnyVal {
  def randomOne: T = Random.shuffle(list).head
}
