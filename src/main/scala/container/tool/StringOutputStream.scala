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
import java.nio.charset.StandardCharsets

class StringOutputStream extends OutputStream:
  private val buffer = new StringBuilder

  override def write(b: Int): Unit = buffer.append(b.toChar)

  override def write(b: Array[Byte], off: Int, len: Int): Unit =
    buffer.append(new String(b, off, len, StandardCharsets.UTF_8))

  override def toString: String = buffer.toString()
