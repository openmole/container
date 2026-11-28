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

object Dockerfile:
  import collection.mutable.ListBuffer
  case class Context(commands: ListBuffer[CommandADT] = ListBuffer())

  object CommandADT:
    case class Run(run: String) extends CommandADT
    case class Env(env: String) extends CommandADT
    case class From(from: String) extends CommandADT
    case class Copy(from: String, to: String) extends CommandADT
    case class Line(line: String) extends CommandADT

  sealed trait CommandADT

  type Command = Context ?=> Unit
  def run(run: String): Command = ctx ?=> ctx.commands += CommandADT.Run(run)
  def env(env: String): Command = ctx ?=> ctx.commands += CommandADT.Env(env)
  def from(from: String): Command  = ctx ?=> ctx.commands += CommandADT.From(from)
  def copy(from: String, to: String): Command = ctx ?=> ctx.commands += CommandADT.Copy(from, to)
  def line(line: String): Command = ctx ?=> ctx.commands += CommandADT.Line(line)


  def apply(f: Context ?=> Unit): String =
    import CommandADT.*
    given context: Context = Context()
    f
    def content =
      context.commands.map:
        case r: Run => s"RUN ${r.run}"
        case e: Env => s"ENV ${e.env}"
        case f: From => s"FROM ${f.from}"
        case c: Copy => s"COPY ${c.from} ${c.to}"
        case l: Line => l.line

    content.mkString("\n")
