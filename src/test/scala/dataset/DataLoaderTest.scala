package dataset

import munit.FunSuite
import java.nio.file.Files
import java.nio.charset.StandardCharsets

class DataLoaderTest extends FunSuite {

  val reader = new DataLoader

  test("TC-01: Successful Parsing of a Standard CSV Line (Valid)") {

    val toRead = "s1,Movie,Dick Johnson Is Dead,Kirsten Johnson,,United States,\"September 25, 2021\",2020,PG-13,90 min,Documentaries,\"As her father nears the end of his life, filmmaker Kirsten Johnson stages his death in inventive and comical ways to help them both face the inevitable\""
    val result = reader.parseLine(toRead)

    assert(result.isDefined, "Expected Some(Vector), but got None")

    val row = result.get

    assertEquals(row.length, 12)
    assertEquals(row(0), "s1")
    assertEquals(row(1), "Movie")
    assertEquals(row(2), "Dick Johnson Is Dead")
    assertEquals(row(3), "Kirsten Johnson")
    assertEquals(row(7), "2020")
  }

  test("TC-02: Handling of Empty Line") {
    val toRead = ""
    val result = reader.parseLine(toRead)
    assert(result.isEmpty, "Expected None for empty input line")
  }

  test("TC-03: Missing Columns (<12 fields)") {
    val toRead = "s2,Movie,Example Title"
    val result = reader.parseLine(toRead)

    assert(result.isEmpty, "Expected None for input line with <12 columns")
  }

  test("TC-04: Excess Columns (>12 fields)") {
    val toRead = "a,b,c,d,e,f,g,h,i,j,k,l,m,n"
    val result = reader.parseLine(toRead)

    assert(result.isEmpty, "Expected None for input line with >12 columns")
  }

  test("TC-05: Non-numeric release_year") {
    val toRead = "s3,Movie,Test Title,NotAYear,USA,Documentary,Director,Cast,Date,Rating,Duration,Description"
    val result = reader.parseLine(toRead)

    assert(result.isEmpty, "Expected None because release_year is not numeric")
  }

  test("TC-06: Empty release_year (Valid Boundary Case)") {

    val toRead =
      "s4,Movie,Some Title,Director Name,Cast Name,USA,\"September 25, 2021\",,PG-13,90 min,Documentary,Description"

    val result = reader.parseLine(toRead)

    assert(result.isDefined, "Expected Some(Vector) for empty release_year")

    val row = result.get
    assertEquals(row.length, 12)
    assertEquals(row(7), "", "release_year should be empty string")
  }


  test("TC-07: Quoted text containing commas") {
    val toRead = "s5,Movie,\"Hello, World\",Director,Cast,USA,Date,2021,Rating,Duration,Category,Description"

    val result = reader.parseLine(toRead)

    assert(result.isDefined, "Expected Some(Vector) for quoted comma text")

    val row = result.get
    assertEquals(row.length, 12)
    assertEquals(row(2), "Hello, World")
  }

  test("TC-08: Handling NA/null Values") {
    val toRead =
      "s6,Movie,NA,2020,USA,Documentary,Director,null,2021,PG-13,90 min,Description"

    val result = reader.parseLine(toRead)

    assert(result.isDefined, "Expected Some(Vector) for NA/null handling")

    val row = result.get
    assertEquals(row(2), "")
    assertEquals(row(7), "")
  }

  test("TC-09: Mixed Valid and Invalid Lines in File") {
    val tempFile = Files.createTempFile("test-mixed", ".csv")
    val content =
      """s1,Movie,Title,Director,Cast,USA,Date Added,2020,PG,90 min,Category,Description
        |
        |a,b,c
        |s2,Show,Another,Director,Cast,UK,Date Added,2019,PG,90 min,Category,Description""".stripMargin

    Files.write(tempFile, content.getBytes(StandardCharsets.UTF_8))

    val result = reader.loadFile(tempFile.toString)

    assertEquals(result.length, 2, "Should load only 2 valid lines")

    Files.delete(tempFile)
  }

  test("TC-10: Empty File Handling") {
    val tempFile = Files.createTempFile("test-empty", ".csv")

    val result = reader.loadFile(tempFile.toString)

    assertEquals(result.length, 0, "Empty file should return empty vector")

    Files.delete(tempFile)
  }

}
