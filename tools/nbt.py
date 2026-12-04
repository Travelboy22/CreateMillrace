"""A tiny NBT reader and writer, enough for structure files (gzip, big-endian, named root compound).

Values: dict = compound, list = list (all items one type), and typed wrappers below for numbers and arrays.
"""
import gzip
import struct


class Byte(int): pass
class Short(int): pass
class Int(int): pass
class Long(int): pass
class Float(float): pass
class Double(float): pass
class IntArray(list): pass


class List(list):
    """A list with an explicit element type id, needed for empty lists."""
    def __init__(self, items=(), tag=None):
        super().__init__(items)
        self.tag = tag


def _tag_of(v):
    if isinstance(v, Byte) or isinstance(v, bool): return 1
    if isinstance(v, Short): return 2
    if isinstance(v, Long): return 4
    if isinstance(v, Int) or isinstance(v, int): return 3
    if isinstance(v, Double): return 6
    if isinstance(v, Float) or isinstance(v, float): return 5
    if isinstance(v, str): return 8
    if isinstance(v, IntArray): return 11
    if isinstance(v, list): return 9
    if isinstance(v, dict): return 10
    raise TypeError(type(v))


def _write_str(out, s):
    b = s.encode("utf-8")
    out.append(struct.pack(">H", len(b)))
    out.append(b)


def _write(out, tag, v):
    if tag == 1: out.append(struct.pack(">b", int(v)))
    elif tag == 2: out.append(struct.pack(">h", v))
    elif tag == 3: out.append(struct.pack(">i", v))
    elif tag == 4: out.append(struct.pack(">q", v))
    elif tag == 5: out.append(struct.pack(">f", v))
    elif tag == 6: out.append(struct.pack(">d", v))
    elif tag == 8: _write_str(out, v)
    elif tag == 11:
        out.append(struct.pack(">i", len(v)))
        out.append(struct.pack(">%di" % len(v), *v))
    elif tag == 9:
        et = getattr(v, "tag", None) or (_tag_of(v[0]) if v else 0)
        out.append(struct.pack(">bi", et, len(v)))
        for item in v:
            _write(out, et, item)
    elif tag == 10:
        for k, item in v.items():
            t = _tag_of(item)
            out.append(struct.pack(">b", t))
            _write_str(out, k)
            _write(out, t, item)
        out.append(b"\x00")
    else:
        raise ValueError(tag)


def save(path, root):
    out = [struct.pack(">b", 10)]
    _write_str(out, "")
    _write(out, 10, root)
    with open(path, "wb") as raw, gzip.GzipFile(fileobj=raw, mode="wb", mtime=0, filename="") as f:
        f.write(b"".join(out))


def load(path):
    data = gzip.open(path).read()
    pos = 0

    def rd(fmt):
        nonlocal pos
        r = struct.unpack_from(fmt, data, pos)
        pos += struct.calcsize(fmt)
        return r[0] if len(r) == 1 else r

    def rstr():
        nonlocal pos
        n = rd(">H")
        s = data[pos:pos + n].decode("utf-8")
        pos += n
        return s

    def rv(t):
        if t == 1: return rd(">b")
        if t == 2: return rd(">h")
        if t == 3: return rd(">i")
        if t == 4: return rd(">q")
        if t == 5: return rd(">f")
        if t == 6: return rd(">d")
        if t == 7: n = rd(">i"); return [rd(">b") for _ in range(n)]
        if t == 8: return rstr()
        if t == 9:
            et, n = rd(">bi")
            return [rv(et) for _ in range(n)]
        if t == 10:
            d = {}
            while True:
                tt = rd(">b")
                if tt == 0: return d
                k = rstr()
                d[k] = rv(tt)
        if t == 11: n = rd(">i"); return [rd(">i") for _ in range(n)]
        if t == 12: n = rd(">i"); return [rd(">q") for _ in range(n)]
        raise ValueError(t)

    rd(">b")
    rstr()
    return rv(10)
