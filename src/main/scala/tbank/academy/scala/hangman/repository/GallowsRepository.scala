package tbank.academy.scala.hangman.repository

import tbank.academy.scala.hangman.presentation.GallowsFrame

trait GallowsRepository {
  def findAllFrames: List[GallowsFrame]
}
