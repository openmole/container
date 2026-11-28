package container

import container.tool.{MultiplexedOutputStream, StringOutputStream}

import java.io.PrintStream
import org.apache.commons.exec.PumpStreamHandler
import org.apache.commons.exec.ShutdownHookProcessDestroyer

import collection.JavaConverters.*

object ProcessUtil:
  val processDestroyer = new ShutdownHookProcessDestroyer

  def execute(cmd: Seq[String], out: PrintStream = System.out, err: PrintStream = System.err, env: Seq[(String, String)] = environmentVariables, throwError: Boolean = false) =
    val runtime = Runtime.getRuntime
    val process = runtime.synchronized:
      runtime.exec(
        cmd.toArray,
        env.map { case (c, v) => s"$c=$v" }.toArray)

    val ret = executeProcess(process, out = out, err = err)

    if !throwError
    then ret
    else
      if ret != 0
      then throw RuntimeException(s"Process ended with non zero value ($ret)")
      else 0

  def executeProcess(process: Process, out: PrintStream = System.out, err: PrintStream = System.err) = 
    val pump = new PumpStreamHandler(out, err)

    pump.setProcessOutputStream(process.getInputStream)
    pump.setProcessErrorStream(process.getErrorStream)

    processDestroyer.add(process)
    try
      pump.start()
      try process.waitFor
      catch
        case e: Throwable ⇒
          def kill(p: ProcessHandle) = p.destroyForcibly()
          process.descendants().forEach(kill)
          kill(process.toHandle)
          throw e
      finally
        pump.stop()
    finally processDestroyer.remove(process)
    process.exitValue

  def environmentVariables = System.getenv().asScala.toSeq

  def executeGetLines(
    cmd: Seq[String],
    out: PrintStream,
    err: PrintStream) =

    val outputContent = StringOutputStream()
    
    successOrThrow(
      cmd,
      out = PrintStream(MultiplexedOutputStream(out, outputContent)),
      err = err
    )
    
    outputContent.toString.split('\n')

  
  def successOrThrow(
    cmd: Seq[String],
    out: PrintStream,
    err: PrintStream) =

    val errorContent = StringOutputStream()

    val ret =
      ProcessUtil.execute(
        cmd,
        out = out,
        err = PrintStream(MultiplexedOutputStream(err, errorContent)))

    if ret != 0
    then throw new RuntimeException(s"Return code was $ret executing command ${cmd.mkString(" ")}, error output was:\n${errorContent.toString}")



  def cmd(c: String | Iterable[String]*) =
    c.flatMap:
      case c: String => Seq(c)
      case c: Iterable[String] => c