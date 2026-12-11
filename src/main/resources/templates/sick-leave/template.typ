#let data = json("data.json")

// Даты приходят в ISO-формате (2026-11-10), показываем как 10.11.2026.
#let fmt-date(iso) = iso.slice(8, 10) + "." + iso.slice(5, 7) + "." + iso.slice(0, 4)

#set page(
  paper: "a4",
  margin: (top: 20mm, bottom: 20mm, left: 25mm, right: 15mm),
)
#set text(font: "Liberation Serif", size: 12pt, lang: "ru")
#set par(justify: true, leading: 0.75em)

#align(center)[
  #text(size: 11pt)[#data.organizationName]
  #v(12mm)
  #text(size: 16pt, weight: "bold")[СПРАВКА]
  #v(2mm)
  #text(size: 12pt)[о временной нетрудоспособности]
  #v(4mm)
  № #data.certificateNumber от #fmt-date(data.issueDate)
]

#v(10mm)

Настоящая справка выдана о том, что
#data.employeeFullName, занимающий(ая) должность #data.position,
отсутствовал(а) на рабочем месте по причине временной
нетрудоспособности в период с #fmt-date(data.sickLeaveFrom)
по #fmt-date(data.sickLeaveTo).

#v(8mm)

Справка выдана для предъявления по месту требования.

#v(20mm)

#grid(
  columns: (1fr, 1fr),
  column-gutter: 15mm,
  [
    #text(size: 10pt)[Руководитель организации] \
    #v(6mm)
    #data.directorName
  ],
  [
    #v(8mm)
    #line(length: 100%)
    #text(size: 9pt)[(подпись)]
  ],
)
