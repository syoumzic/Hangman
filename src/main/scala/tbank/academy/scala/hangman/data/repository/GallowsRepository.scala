package tbank.academy.scala.hangman.data.repository

import tbank.academy.scala.hangman.domain.service.GallowsFrame

trait GallowsRepository[F[_]] {
  def findAllFrames: F[List[GallowsFrame]]
}
