package dataset

import scala.io.Source
import scala.util.Try
import scala.annotation.tailrec

class DataLoader:
  
  def parseLine(line: String): Option[Vector[String]] =
    Option.when(line.trim.nonEmpty):
      parseCSVLine(line)
    .flatten
    .filter(_.length == 12)
    .map(normalizeFields)
    .filter(validateReleaseYear)
  
  private def normalizeFields(fields: Vector[String]): Vector[String] =
    fields.map:
      case "NA" | "null" => ""
      case field => field
      
  private def validateReleaseYear(fields: Vector[String]): Boolean =
    fields(7).isEmpty || isValidInteger(fields(7))
  
  private def parseCSVLine(line: String): Option[Vector[String]] =
    try
      case class State(
                        fields: Vector[String],
                        current: String,
                        inQuotes: Boolean
                      )

      @tailrec
      def parse(pos: Int, state: State): Vector[String] =
        if pos >= line.length then
          state.fields :+ state.current.trim
        else
          val char = line.charAt(pos)
          (char, state.inQuotes) match
            case ('"', _) =>
              parse(pos + 1, state.copy(inQuotes = !state.inQuotes))
            case (',', false) =>
              parse(pos + 1, State(state.fields :+ state.current.trim, "", false))
            case (c, _) =>
              parse(pos + 1, state.copy(current = state.current + c))

      Some(parse(0, State(Vector.empty, "", false)))
    catch
      case _: Exception => None
  
  private def isValidInteger(str: String): Boolean =
    Try(str.toInt).isSuccess
  
  def loadFile(path: String): Vector[Vector[String]] =
    try
      val source = Source.fromFile(path)
      try
        source.getLines()
          .flatMap(parseLine)
          .toVector
      finally
        source.close()
    catch
      case _: Exception => Vector.empty