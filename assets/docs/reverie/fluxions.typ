#import "@preview/cetz:0.5.3": canvas, draw

#let rune-fill() = (
    paint: text.fill,
    thickness: 0.525pt,
    cap: "round",
    join: "round",
)

#let rune-nil() = draw.line((-0.25, 0.), (0., 0.25), (0.25, 0.), (0., -0.25), close: true)

#let rune-feats = (
    () => draw.line(fill: text.fill, (-0.25, 0.), (0., 0.25), (0.25, 0.), (0., -0.25), close: true),
    () => draw.line((-0.5, 0.), (0., 0.5), (0.5, 0.), (0., -0.5), close: true),
    () => draw.line((-0.25, 0.), (-0.25, 0.5), (0, 0.75), (0, 0.25)),
    () => draw.line((0.25, 0.), (0.25, -0.5), (0., -0.75), (0., -0.2575)),
    () => draw.line((0., 0.25), (0., 1.), (0.5, 0.5), (0.5, 0.), (0.25, 0.)),
    () => draw.line((0, -0.25), (0., -1.), (-0.5, -0.5), (-0.5, 0.), (-0.25, 0.)),
)

#let rune-combinations = (
    str(1.bit-lshift(1).bit-or(1.bit-lshift(2))): () => draw.line(
        (-0.25, 0.),
        (-0.25, 0.25),
        (0, 0.5),
        (0, 0.25),
        fill: text.fill,
    ),
    str(1.bit-lshift(1).bit-or(1.bit-lshift(3))): () => draw.line(
        (0.25, 0.),
        (0.25, -0.25),
        (0., -0.5),
        (0., -0.2575),
        fill: text.fill,
    ),
)

#let rune-inline = state("fluxions:rune-inline", true)
#let with-rune-inlined(inline, body) = context {
    let prev = rune-inline.get()
    rune-inline.update(inline)
    body
    rune-inline.update(prev)
}

#let rune-bit(order, inline: auto) = context box(
    inset: if inline == auto and rune-inline.get() or type(inline) == bool and inline {
        (top: -0.35em, bottom: -0.35em)
    } else { 0pt },
    clip: false,
    {
        let o = order
        while o >= 6 {
            canvas(length: 1em, baseline: (0., -0.35em), {
                draw.set-style(stroke: rune-fill())
                rune-nil()
            })

            o -= 6
        }

        canvas(length: 1em, baseline: (0., -0.35em), {
            draw.set-style(stroke: rune-fill())

            rune-nil()
            rune-feats.at(o)()
        })
    },
)

#let rune(num, inline: auto) = context box(
    inset: if inline == auto and rune-inline.get() or type(inline) == bool and inline {
        (top: -0.35em, bottom: -0.35em)
    } else { 0pt },
    clip: false,
    {
        let n = num
        while true {
            let place = calc.rem(n, 64)
            n = calc.quo(n, 64)

            canvas(length: 1em, baseline: (0., -0.35em), {
                draw.set-style(stroke: rune-fill())

                rune-nil()
                for (bit, feat) in rune-feats.enumerate() {
                    if place.bit-and(1.bit-lshift(bit)) != 0 { feat() }
                }

                for (comb, feat) in rune-combinations {
                    let c = int(comb)
                    if place.bit-and(c) == c {
                        feat()
                    }
                }
            })

            if n == 0 { break }
        }
    },
)

#let rune-add(inline: auto) = context box(
    inset: if inline == auto and rune-inline.get() or type(inline) == bool and inline {
        (top: -0.35em, bottom: -0.35em)
    } else { 0pt },
    clip: false,
    canvas(length: 1em, baseline: (0., -0.35em), {
        draw.set-style(stroke: rune-fill())
        draw.merge-path({
            draw.line((-0.3, 0), (-0.2, 0))

            draw.bezier((-0.2, 0), (0, 0), (-0.175, 0.35), (-0.025, 0.35))
            draw.bezier((0, 0), (0.2, 0), (0.025, -0.35), (0.175, -0.35))

            draw.line((0.3, 0), (0.2, 0))
        })
    }),
)

#let rune-spoken-impl(n, first, ordinal, place, words) = {
    let i = calc.rem(n, 8)
    n = calc.quo(n, 8)

    if i != 0 or (first and n == 0) {
        let place-prefix = if place == 0 {
            ""
        } else {
            let within = calc.rem(place, 4)
            let shuttle-index = calc.quo(place, 4)

            let local-prefix = ("", "ply", "skein", "bolt").at(within)

            if shuttle-index == 0 {
                local-prefix + "-"
            } else {
                let index-prefix = if shuttle-index == 1 {
                    ""
                } else {
                    let index-name = rune-spoken-impl(shuttle-index, true, true, 0, ()).join(" ")
                    index-name + if shuttle-index < 8 { "-" } else { "--" }
                }

                index-prefix + local-prefix + "shuttle-"
            }
        }

        let names = if ordinal and n == 0 {
            ("zeroth", "first", "second", "third", "fourth", "fifth", "sixth", "seventh")
        } else {
            ("zero", "one", "two", "three", "four", "five", "six", "seven")
        }

        words.push(place-prefix + names.at(i))
    }

    if n != 0 {
        words = rune-spoken-impl(n, false, ordinal, place + 1, words)
    }

    words
}

#let rune-spoken(n, ordinal: false) = rune-spoken-impl(n, true, ordinal, 0, ()).join(" ")

#let fluxions(body) = {
    show regex("[0-9]+"): it => rune(int(it.text))
    show "+": it => rune-add()

    body
}

#with-rune-inlined(false)[
    #grid(
        columns: 8,
        align: center + horizon,
        inset: 2pt,

        ..range(0, 64).map(n => rune(n))
    )
]
