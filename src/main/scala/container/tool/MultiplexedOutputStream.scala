package container.tool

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

import java.io.OutputStream
import reflect.Selectable.reflectiveSelectable

object MultiplexedOutputStream:
  type M = {
    def write(i: Int): Unit
    def flush(): Unit
  }

  def apply(streams: M*) = new MultiplexedOutputStream(streams)

class MultiplexedOutputStream(streams: Seq[MultiplexedOutputStream.M]) extends OutputStream:
  override def write(i: Int): Unit = streams.foreach(_.write(i))
  override def flush(): Unit = streams.foreach(_.flush())
