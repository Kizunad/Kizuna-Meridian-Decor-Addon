"""黄琉璃瓦：灰瓦那套的贴图逐档换成黄釉，模型共用（子模型只换贴图）。木构部分（椽子、博风板）不动。"""
import numpy as np
from kit import H
GREY = H("1f2022 28292b 323335 3d3e40 48494c 545659 63666a 747779 868988")
GOLD = H("5a3008 7c470b a0630f bd7c17 d39426 e2aa37 edbd4c f5d06c fbe49c")
def recolor(im):
    out = im.copy(); n = 0
    for a, b in zip(GREY, GOLD): m = (im == np.array(a, np.uint8)).all(-1); out[m] = b; n += m.sum()
    return out
