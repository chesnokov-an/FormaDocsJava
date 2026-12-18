#let data = json("data.json")

// Даты приходят в ISO-формате (2026-12-11), показываем как 11.12.2026.
#let fmt-date(iso) = iso.slice(8, 10) + "." + iso.slice(5, 7) + "." + iso.slice(0, 4)

#set page(
  paper: "a4",
  margin: (top: 20mm, bottom: 20mm, left: 25mm, right: 15mm),
)
#set text(font: "Liberation Serif", size: 12pt, lang: "ru")
#set par(justify: true, leading: 0.75em)

#align(right)[
  #data.organizationName \
  #data.directorName
]

#v(20mm)

#align(center)[
  #text(size: 16pt, weight: "bold")[ЗАЯВЛЕНИЕ]
  #v(2mm)
  #text(size: 12pt)[о предоставлении отпуска]
]

#v(15mm)

Я, #data.employeeFullName, занимающий(ая) должность #data.position,
прошу предоставить мне ежегодный оплачиваемый отпуск
с #fmt-date(data.vacationFrom) по #fmt-date(data.vacationTo).

#v(20mm)

#grid(
  columns: (1fr, 1fr),
  column-gutter: 15mm,
  [
    #fmt-date(data.applicationDate)
  ],
  [
    #v(6mm)
    #line(length: 100%)
    #text(size: 9pt)[(подпись)]
  ],
)
