package container

/*
 * Copyright (C) 2026 Romain Reuillon
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU Affero General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU Affero General Public License for more details.
 *
 * You should have received a copy of the GNU Affero General Public License
 * along with this program.  If not, see <http://www.gnu.org/licenses/>.
 */

import java.io.{File, PrintStream}
import tool.{MultiplexedOutputStream, StringOutputStream}

object Buildah:
  case class BuildahImage(id: String)

  private def rootValue(root: Option[File]) = root.toSeq.flatMap(r => Seq("--root", r.getAbsolutePath))

  def buildDockerFile(
    directory: File,
    layers: Boolean = true,
    root: Option[File] = None,
    noCache: Boolean = false,
    pull: Option[String] = None,
    output: PrintStream = tool.outputLogger,
    error: PrintStream = tool.outputLogger): BuildahImage =

    def layersValue = if layers then Seq("--layers") else Seq()
    def noCacheValue = if noCache then Seq("--no-cache") else Seq()
    def pullValue = pull.map(p => s"--pull=$p")

    val hash =
      ProcessUtil.executeGetLines(
        ProcessUtil.cmd(
          "buildah",
          rootValue(root),
          "build",
          noCacheValue,
          pullValue,
          layersValue,
          directory.getAbsolutePath),
        out = output,
        err = error).last

    BuildahImage(hash)
  
  def load(
    image: File,
    root: Option[File] = None,
    output: PrintStream = tool.outputLogger,
    error: PrintStream = tool.outputLogger) =
    val hash =
      ProcessUtil.executeGetLines(
        ProcessUtil.cmd(
          "buildah",
          rootValue(root),
          "pull",
          s"docker-archive:${image.getAbsolutePath}"),
        out = output,
        err = error).last

    BuildahImage(hash)

  def saveOCIDirectory(
    buildahImage: BuildahImage,
    file: File,
    root: Option[File] = None,
    output: PrintStream = tool.outputLogger,
    error: PrintStream = tool.outputLogger) =

    ProcessUtil.successOrThrow(
      ProcessUtil.cmd(
        "buildah",
        rootValue(root),
        "push",
        buildahImage.id,
        s"""oci:${file.getAbsolutePath}:${buildahImage.id}"""
      ),
      out = output,
      err = error
    )

    OCIDirectory(file, Some(buildahImage.id))


  def copy(
    buildahImage: BuildahImage,
    copy: Seq[(File, String)],
    root: Option[File] = None,
    output: PrintStream = tool.outputLogger,
    error: PrintStream = tool.outputLogger) =

    val h0 =
      ProcessUtil.executeGetLines(
        ProcessUtil.cmd(
          "buildah",
          rootValue(root),
          "from",
          buildahImage.id
        ),
        out = output,
        err = error
      ).last

    try
      for
        (from, to) <- copy
      do
        ProcessUtil.successOrThrow(
          ProcessUtil.cmd(
            "buildah",
            rootValue(root),
            "copy",
            h0,
            from.getAbsolutePath,
            to),
          out = output,
          err = error)

      val h2 =
        ProcessUtil.executeGetLines(
          ProcessUtil.cmd(
            "buildah",
            rootValue(root),
            "commit",
            h0
          ),
          out = output,
          err = error).last

      BuildahImage(h2)
    finally
      ProcessUtil.successOrThrow(
        ProcessUtil.cmd(
          "buildah",
          rootValue(root),
          "rm",
          h0
        ),
        out = output,
        err = error)