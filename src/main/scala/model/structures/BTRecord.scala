package model.structures

case class BTRecord(
                   id: Int,
                   payload: Map[String, String]
                 ){

  override def toString: String =
    s"Record(id=$id, fields=${payload.mkString(", ")})"


  def getField(field: String): Option[String] =
    payload.get(field)

  def fromShowData(showId: Int, title: String, year: String, director: String): BTRecord =
    BTRecord(
      id = showId,
      payload = Map(
        "title" -> title,
        "year" -> year,
        "director" -> director
      )
    )

}