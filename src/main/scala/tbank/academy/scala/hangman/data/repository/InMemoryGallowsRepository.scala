package tbank.academy.scala.hangman.data.repository

import cats.Applicative
import tbank.academy.scala.hangman.domain.service.GallowsFrame

import cats.implicits.*

object InMemoryGallowsRepository {
  def build[F[_]](using A: Applicative[F]): F[InMemoryGallowsRepository[F]] = InMemoryGallowsRepository[F]().pure
}

case class InMemoryGallowsRepository[F[_]]()(using A: Applicative[F]) extends GallowsRepository[F] {
  private val gallowsFrames: List[GallowsFrame] = List(
    """
          |
          |
          |
          |
          |
          |
          |               
          |""".stripMargin,
    """
          |    /----\
          |    |    |
          |         |
          |         |
          |         |
          |         |
          |  ______/ \____
          |""".stripMargin,
    """
          |    /----\
          |    |    |
          |    {}   |
          |         |
          |         |
          |         |
          |  ______/ \____
          |""".stripMargin,
    """
          |    /----\
          |    |    |
          |    {}   |
          |    }{   |
          |         |
          |         |
          |  ______/ \____
          |""".stripMargin,
    """
          |    /----\
          |    |    |
          |    {}   |
          |   /}{   |
          |         |
          |         |
          |  ______/ \____
          |""".stripMargin,
    """
          |    /----\
          |    |    |
          |    {}   |
          |   /}{\  |
          |         |
          |         |
          |  ______/ \____
          |""".stripMargin,
    """
          |    /----\
          |    |    |
          |    {}   |
          |   /}{\  |
          |    /    |
          |         |
          |  ______/ \____
          |""".stripMargin,
    """
          |    /----\
          |    |    |
          |    {}   |
          |   /}{\  |
          |    /\   |
          |         |
          |  ______/ \____
          |""".stripMargin
  )

  override def findAllFrames: F[List[GallowsFrame]] = gallowsFrames.pure
}
