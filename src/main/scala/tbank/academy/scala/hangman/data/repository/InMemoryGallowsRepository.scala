package tbank.academy.scala.hangman.data.repository

import cats.effect.IO
import cats.implicits.*
import tbank.academy.scala.hangman.domain.service.GallowsFrame

object InMemoryGallowsRepository {
  def build: IO[InMemoryGallowsRepository] = InMemoryGallowsRepository().pure
}

case class InMemoryGallowsRepository() extends GallowsRepository {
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

  override def findAllFrames: List[GallowsFrame] = gallowsFrames
}
