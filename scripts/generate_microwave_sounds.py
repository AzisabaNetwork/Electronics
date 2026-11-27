"""Synthesize the microwave's mono Vorbis sounds. Requires soundfile."""

from math import exp, sin, tau
from pathlib import Path
from random import Random

import soundfile


RATE = 44100
OUTPUT = (
    Path(__file__).resolve().parents[1]
    / "resource-pack/assets/electronics/sounds/microwave"
)


def tone(frequency, time):
    return sin(tau * frequency * time)


def render(name, duration, signal, fade):
    sample_count = round(RATE * duration)
    samples = []
    for index in range(sample_count):
        time = index / RATE
        edge = min(1, time / fade, (sample_count - 1 - index) / (RATE * fade))
        samples.append(signal(time) * edge)
    soundfile.write(OUTPUT / f"{name}.ogg", samples, RATE, subtype="VORBIS")


def main():
    OUTPUT.mkdir(parents=True, exist_ok=True)
    noise = Random(2718)
    render("start", 0.10, lambda t: exp(-55 * t) * (
        0.40 * tone(480, t) + 0.25 * noise.uniform(-1, 1)
    ), 0.002)
    render("running", 0.30, lambda t: (
        0.20 * tone(120, t) + 0.08 * tone(240, t) + 0.04 * tone(360, t)
    ) * (0.90 + 0.10 * tone(30, t)), 0.012)
    render("done", 0.85, lambda t: (
        0.40 * exp(-5.5 * t) * tone(1380, t)
        + 0.17 * exp(-12 * t) * tone(2285, t)
        + 0.09 * exp(-18 * t) * tone(3757, t)
    ), 0.003)
    render("spark", 0.14, lambda t: exp(-31 * t) * (
        0.55 * noise.uniform(-1, 1) + 0.19 * tone(2750 - 2400 * t, t)
    ), 0.001)


if __name__ == "__main__":
    main()
