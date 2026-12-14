#import "../fluxions.typ": fluxions, rune, rune-bit, rune-spoken, with-rune-inlined

#show: fluxions

#set document(title: [Foundational Fluxions], author: ("Malachite Auvren", "Azurite Auvren"))
#set page(
    paper: "a4",
    header: align(right + horizon, context document.title),
    numbering: "1",
    margin: (x: 25mm, y: 25mm),
)

#show divider: set block(above: 3em, below: 4em)

#set heading(numbering: "1.1")
#show heading: set block(below: 2em)
#show heading: set text(size: 14pt)

#set par(justify: true, first-line-indent: (amount: 2em, all: true), leading: 0.75em, spacing: 2em)

#show quote.where(block: true): it => {
    set text(size: 1.2em)
    set par(justify: false)

    pad(x: 3em)[
        #grid(
            columns: (0pt, 1fr),
            column-gutter: 0.2em,
            align: (right + top, left + top),

            text(size: 3em, fill: gray)["], emph(it.body),
        )
    ]
}
#set quote(block: true, quotes: false)

#set text(
    font: "New Computer Modern",
    size: 11pt,
)

#set table(stroke: none, gutter: 2pt)
#set table.hline(stroke: 0.6pt)
#set table.vline(stroke: 0.6pt)

#show title: set align(center)
#show title: set block(below: 2em)
#show title: set text(size: 17pt)

#title()
#table(
    columns: (1fr, 1fr),
    align: center,
    [Regent, Malachite Auvren], [41#super[st] Link, Azurite Auvren],
)

#align(center)[
    #set par(justify: false)

    In this discourse, we attempt to conjure a new hypothetical symbolic language for describing quantities and reasoning about their relationships, with the aim of applying such reasoning to day-to-day problems through logical modeling.

    We call this language, and the discipline concerned with its study, *Fluxions*. This chapter introduces its foundations: the representation of quantities through runes, the construction of strings, the formulation of bindings between those strings, and the manipulation of such bindings to establish assertions.
]

#divider()

= Into the world of quantitative symbolic modeling <sec:into-the-world-of-quantitative-symbolic-modeling>

First of all, we need to define what counting even _is_ in our hypothetical grand language of runes. More specifically, there needs to be a deterministic representation of _quantities_ that can be easily inscribed to---and interpreted from---the logical language that we are conjuring.

To count is to determine how much there _is_ of _something_. Before we ask how much there is, we may first ask whether there is anything at all; we distinguish absence from presence. Consider this customary excerpt

#quote[
    A newborn Soul, purest of all, \
    To nothing yet bound, \
    A fleeting light without a home, \
    Let flesh be bound ere it fades.
]

To bring a sense of familiarity, let us put a vessel in place of this hypothetical _something_ for us to work with. A newborn Soul is bare; it binds into nothing, and quickly disintegrates if left be. In the ephemeral, critical moments before a fitting body is bound, we may conclude that a newborn Soul is without a vessel; that is, there is a notable _absence_ of vessels within the context of the Soul. We define this quantity of absence as the _zero_ value---runically, this is the 0 glyph.

Suppose, then, that the Soul is bound into a fitting body. Whereas there was _none_, there is now _a_ vessel to be counted. We give this quantity the name _one_, runically described with the 1 glyph. However, presence alone does not distinguish a single vessel from several---to count beyond this, we must learn to distinguish one from another.

Let us now consider another Soul, likewise bound into its own vessel. Taken together, the vessels are now no longer described by _one_; this quantity, the quantity that is the direct successor of _one_, shall be defined as _two_, inscribed runically with the 2 glyph. Should another vesselbound Soul join them, we obtain _three_, inscribed 3.

#with-rune-inlined(false, figure(
    table(
        columns: 5,
        align: (x, y) => (if x == 0 { right } else { center }) + horizon,

        [Quantity], ..range(0, 3, inclusive: true).map(n => emph(rune-spoken(n))),
        [Rune], ..range(0, 3, inclusive: true).map(n => [#n]),

        table.hline(y: 1, start: 1),
        table.vline(x: 1),
    ),
    caption: [Runes of quantities _zero_ through _three_],
))

Compare these runic glyphs. _Two_ is distinguished by an outer diamond, while _three_ bears both that outer boundary and a filled core; that is, _three_ bears the resemblance of both _one_ and _two_ combined. Thus, _three_ records a pair together with a single vessel.

Do also note that, in all of these glyphs thus far, a semblance of _zero_---the 0 glyph---can be observed. We retain this inner boundary as a reminder that a record of any quantity, paired with _zero_, is equivalent to that quantity itself. The count of a vesselbound Soul (quantifies as 1) together with an unbound newborn Soul (quantifies as 0), with respect to vessels, is still equivalent to 1.

Continuing the hypothetical scenario, suppose another vesselbound Soul joins the _three_. We may now rearrange the vessels into a record of a pair together with another, with no lone vessel remaining. This quantity we call _four_, inscribed 4. Observe that neither the filled core of _one_ nor the outer diamond of _two_ is marked; instead, an unfamiliar stroke begins anew, extending above and to the left of the central boundary. This stroke records a pair of pairs.

A further vessel gives us _five_, inscribed 5; a pair of pairs together with _one_. Beginning again with _four_, an additional pair gives us _six_, inscribed 6; adding a lone vessel gives us _seven_, inscribed 7. Each feature thus records a particular grouping: a single element, a pair, or a pair of pairs. When two groups of the same *order* are gathered, they are recorded as one group of the immediate next order. Each order is recorded at most once within a glyph; whenever a pair of groups of the same order occur, they must be replaced by a single group of the next order---this is established as the *unique order rule*.

More precisely, a group of order *zero* contains _one_ element---in this case a vessel. Therefore, a pair of those vessels, which is to say a pair of groups of order *zero*, are coalesced as a single group of order *one*, which contains _two_ elements. Likewise, a pair of pairs of vessels, which is equivalently a pair of groups of order *one*, are coalesced as a single group of order *two*, which contains _four_ elements. We continue in this manner, assigning a distinct feature to each group order.

#with-rune-inlined(false)[#figure(
    table(
        columns: 7,
        align: (x, y) => (if x == 0 { right } else { center }) + horizon,

        [Group order], ..range(0, 5, inclusive: true).map(n => emph(rune-spoken(n))),
        [Group glyph], ..range(0, 5, inclusive: true).map(n => rune-bit(n)),

        table.hline(y: 1, start: 1),
        table.vline(x: 1),
    ),
    caption: [Glyphs of group *orders*],
) <tab:glyphs-of-group-orders>]

Finally, consider now a successor of _seven_. Its three recorded groups---a single vessel, a pair, and a pair of pairs; equivalently a group of order *zero*, *one*, and *two* respectively---must accommodate a further lone vessel. The _two_ single vessels form a pair; the pair of pairs then form a group of order *two*; and the pair of groups of that order form a single group of order *three*. We call this quantity, as traditionally defined by our existing spoken quantitative system, _#rune-spoken(8)_, inscribed 8. The lower-order features are left unmarked, for their quantities are now accounted for entirely by the new group.

As one last brief demonstration before moving on, the #rune-spoken(8) immediate successors to _#rune-spoken(8)_ alongside their runic glyphs are

#with-rune-inlined(false, figure(
    table(
        columns: 2,
        align: center + horizon,

        [Quantity], [Rune],
        ..range(9, 16, inclusive: true).map(n => (emph(rune-spoken(n)), [#n])).flatten(),

        table.hline(y: 1),
        table.vline(x: 1, start: 1),
    ),
    caption: [Runes of quantities _#rune-spoken(9)_ to _#rune-spoken(16)_],
))

#pagebreak()
= Emergence of strings as a manner of expressions

As shown in #ref(<tab:glyphs-of-group-orders>), there are six different group orders represented within a glyph, each with its own size class. The maximum representable quantity in a runic glyph is, therefore, a figure that corresponds to a glyph with all group orders available: 63, or _#rune-spoken(63)_ in spoken terms, which has all group orders #rune-bit(0) #rune-bit(1) #rune-bit(2) #rune-bit(3) #rune-bit(4) #rune-bit(5).

Consider the successor of _#rune-spoken(63)_, which we know in spoken terms to be defined as _#rune-spoken(64)_. As with the implied thought process in #ref(<sec:into-the-world-of-quantitative-symbolic-modeling>), a successor is obtained by introducing 1. By the *unique order rule*, this newly introduced 1 causes the groups to cascade until only a single group of order *six* remains. This resulting quantity, which we call _#rune-spoken(64)_, has no assigned feature within a single glyph.

Rather than introducing a new feature, we allocate a new *place* for an existing glyph to take place. A glyph in this place records the quantity in terms of _whole skeins_, while the original place records individual elements. This new place effectively has a higher *base order*---#rune-bit(0) in that place corresponds to order *six*, #rune-bit(1) to *seven*, and so on. The places are joined together in an ascending manner, with those of lesser base order put before those of greater base order. Runic glyphs with multiple places are dubbed *compound numerals*; likewise, those with a single place are *simple numerals*.

Thus, _#rune-spoken(64)_ is inscribed runically as a compound numeral 64: the skein place bears the glyph for _one_, while the individual place bears _zero_. Its successor, _#rune-spoken(65)_, inscribed 65, records one skein together with one remaining element. The same glyph may therefore contribute different quantities according to its designated place within a compound numeral.

Some fairly large numbers to exemplify this positional principle in action are

#with-rune-inlined(false, figure(
    table(
        columns: 2,
        align: center + horizon,

        [Quantity], [Rune],
        ..(66, 123, 314159, 271828, 1029384756).map(n => (emph(rune-spoken(n)), [#n])).flatten(),

        table.hline(y: 1),
        table.vline(x: 1, start: 1),
    ),
    caption: [Compound rune examples],
))

We have named the successor of _#rune-spoken(63)_ as _#rune-spoken(64)_, inscribed 64, yet the act by which we reached it deserves its own inscription: we introduced one further element into the quantity already counted. This act of gathering of two quantities shall be referred to as  *joining*.

Let us reconsider the overarching example of vesselbound Souls: suppose that an unbound newborn Soul is bound to a vessel, and subsequently joined by a presence of another vesselbound Soul. This has been previously established as an initial quantity of _zero_, inscribed 0, and both the attached vessel and separate vesselbound Soul each contribute as a single successor to the resultant quantity. We have declared this result to be the quantity _two_, inscribed 2, but the act of gathering itself which results in this quantity has not been formalized in terms of runic symbols.

Therefore, our goal is to _express_ these actions as something in terms of quantities and acts over those quantities. Let a *string* be a symbolic representation of quantities, and an *operation* be an act over one or more strings (the *operands*) with a prescribed notation (the *operator*). A numeral is thus the simplest form of string, because it can be resolved into itself, a numeral---a representation of quantity. A string is constructed according to the following rudimentary rules

- a numeral is a string; and
- applying a defined operator to the required number of operand strings form a string.

The process of determining the quantity represented by a string is called *resolution*. For the strings considered here, this is accomplished by carrying out their operations according to their rules until a numeral remains. A numeral alone, as similarly stated before, requires no further operation and resolves into itself.

Let *joining* be an operation over two operands which results in a string that records both of these operands counted together, represented by the infix glyph + as its operator. Applied into the example, we therefore declare that

- 0 represents the initial value, the unbound newborn Soul we started with;
- 0+1 represents the quantity at which the Soul becomes bound with its own vessel; and
- 0+1+1 represents the final quantity at which the now vesselbound Soul is approached by another.

The act of gathering quantities is now properly defined as the + operation pertaining to strings, which is resolved with the familiar *unique order rule*: first resolve each operand into a numeral, then collect all groups in both operands, retaining every occurrence and accounting for place value, and subsequently, while there are a pair of groups of the same order, replace that pair with a single group of the immediate successive order.

For chains containing only joining operations, resolution proceeds from left to right: select the two leftmost numerals and the joining operator between them, resolve that substring, and replace it with the resulting numeral. Each replacement reduces the number of joining operations by one, and repeat until a single numeral remains--this principle of _reduction_ will also be used when other operations are introduced.

The string 0+1+1 is therefore resolved by first breaking it up into 0+1, resolving it according to the *unique order rule*, and threading it back together with +1, which was the rest of the entire string, into another string that is to be resolved with the same method, until there is nothing left to reduce. This may be visualized as

#with-rune-inlined(false, figure(
    table(
        columns: 5,
        align: center + horizon,

        [String], [Selected substring], [Rest of the string], [Groups], [Resolution],
        [0+1+1], [0+1], [+1], rune-bit(0), [1],
        [1+1], [1+1], [---], [#rune-bit(0) #rune-bit(0)], [2],

        table.hline(y: 1), table.hline(y: 2),
        table.vline(x: 1, start: 1), table.vline(x: 3, start: 1), table.vline(x: 4, start: 1),
    ),
    caption: [0+1+1 resolution],
))

Thus, the string 0+1+1 resolves into 2, which successfully expresses the aforementioned example of vesselbound Souls in symbolic terms.

For the sake of completeness, let us resolve "_#rune-spoken(3)_, joined by _#rune-spoken(27)_, joined by _#rune-spoken(81)_, joined by _#rune-spoken(243)_," a considerably larger quantity, in a similar fashion. The tabular cells for joint groups are split into an upper row that lists all groups before coalescing with the *unique order rule*, and a lower row that lists them afterward.

#with-rune-inlined(false, figure(
    table(
        columns: 5,
        align: center + horizon,
        inset: (x, y) => if x == 3 and y > 0 { 0pt } else { 5pt },

        [String], [Selected substring], [Rest of the string], [Groups], [Resolution],
        [3+27+81+243],
        [3+27],
        [+81+243],
        table(
            (0, 0, 1, 1, 3, 4).map(n => rune-bit(n)).join(" "),
            (1, 2, 3, 4).map(n => rune-bit(n)).join(" "),
            table.hline(y: 1),
        ),
        [30],
        [30+81+243],
        [30+81],
        [+243],
        table(
            (0, 1, 2, 3, 4, 4, 6).map(n => rune-bit(n)).join(" "),
            (0, 1, 2, 3, 5, 6).map(n => rune-bit(n)).join(" "),
            table.hline(y: 1),
        ),
        [111],
        [111+243],
        [111+243],
        [---],
        table(
            ((0, 0, 1, 1, 2, 3), (4, 5, 5, 6, 6, 7)).map(a => a.map(n => rune-bit(n)).join(" ")).join("\n"),
            (01, 5, 6, 8).map(n => rune-bit(n)).join(" "),
            table.hline(y: 1),
        ),
        [354],

        table.hline(y: 1), table.hline(y: 2), table.hline(y: 3),
        table.vline(x: 1, start: 1), table.vline(x: 3, start: 1), table.vline(x: 4, start: 1),
    ),
    caption: [3+27+81+243 resolution],
))

Thus, the expression "_#rune-spoken(3)_, joined by _#rune-spoken(27)_, joined by _#rune-spoken(81)_, joined by _#rune-spoken(243)_," inscribed symbolically with the string 3+27+81+243, resolves to 354 which is customarily dubbed _#rune-spoken(354)_.

#pagebreak()
= Binding these strings together

The principles of Fluxions that have been built so far have allowed us to _express_ some quantities and actions operated over them in a symbolic way. This has enabled the representation of some rudimentary---yet realistic all the same---scenarios that in one way or another depict quantitative reasoning and resolutions, within the domain of runic glyphs.
