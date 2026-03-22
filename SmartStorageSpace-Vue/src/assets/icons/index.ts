import { h } from 'vue'

const createIcon = (...elements: any[]) => () => elements

export const User = createIcon(
  h('path', { d: 'M20 21v-2a4 4 0 0 0-4-4H8a4 4 0 0 0-4 4v2' }),
  h('circle', { cx: 12, cy: 7, r: 4 })
)

export const Medal = createIcon(
  h('circle', { cx: 12, cy: 8, r: 6 }),
  h('path', { d: 'M15.477 12.89L14 15l-1.5-2.11' })
)

export const ArrowLeft = createIcon(h('path', { d: 'M19 12H5M12 19l-7-7 7-7' }))

export const ArrowRight = createIcon(h('path', { d: 'M5 12h14M12 5l7 7-7 7' }))

export const Menu = createIcon(
  h('line', { x1: 4, y1: 6, x2: 20, y2: 6 }),
  h('line', { x1: 4, y1: 12, x2: 20, y2: 12 }),
  h('line', { x1: 4, y1: 18, x2: 20, y2: 18 })
)

export const DArrowLeft = createIcon(h('path', { d: 'M11 17l-5-5 5-5M18 17l-5-5 5-5' }))

export const DArrowRight = createIcon(h('path', { d: 'M13 17l5-5-5-5M6 17l5-5-5-5' }))

export const Box = createIcon(
  h('path', { d: 'M21 16V8a2 2 0 0 0-1-1.73l-7-4a2 2 0 0 0-2 0l-7 4A2 2 0 0 0 3 8v8a2 2 0 0 0 1 1.73l7 4a2 2 0 0 0 2 0l7-4A2 2 0 0 0 21 16z' }),
  h('polyline', { points: '3.27 6.96 12 12.01 20.73 6.96' }),
  h('line', { x1: 12, y1: 22.08, x2: 12, y2: 12 })
)

export const Grid = createIcon(
  h('rect', { x: 3, y: 3, width: 7, height: 7 }),
  h('rect', { x: 14, y: 3, width: 7, height: 7 }),
  h('rect', { x: 14, y: 14, width: 7, height: 7 }),
  h('rect', { x: 3, y: 14, width: 7, height: 7 })
)

export const Briefcase = createIcon(
  h('rect', { x: 2, y: 7, width: 20, height: 14, rx: 2, ry: 2 }),
  h('path', { d: 'M16 21V5a2 2 0 0 0-2-2h-4a2 2 0 0 0-2 2v16' })
)

export const Suitcase = createIcon(
  h('path', { d: 'M8.5 2H15.5a2 2 0 0 1 2 2v3a2 2 0 0 0 2 2h1a2 2 0 0 0 2-2v3a2 2 0 0 1-2 2h-7' }),
  h('path', { d: 'M5.5 14h13' }),
  h('path', { d: 'M5.5 18h13' })
)

export const Clock = createIcon(
  h('circle', { cx: 12, cy: 12, r: 10 }),
  h('polyline', { points: '12 6 12 12 16 14' })
)

export const Timer = createIcon(
  h('path', { d: 'M10 2h4' }),
  h('path', { d: 'M12 14v-4' }),
  h('path', { d: 'M4 13a8 8 0 0 1 8-7 8 8 0 1 1 0 16v-1a7 7 0 0 0-7-7h-1z' })
)

export const Calendar = createIcon(
  h('rect', { x: 3, y: 4, width: 18, height: 18, rx: 2, ry: 2 }),
  h('line', { x1: 16, y1: 2, x2: 16, y2: 6 }),
  h('line', { x1: 8, y1: 2, x2: 8, y2: 6 }),
  h('line', { x1: 3, y1: 10, x2: 21, y2: 10 })
)

export const Money = createIcon(h('path', { d: 'M12 1v22M17 5H9.5a3.5 3.5 0 0 0 0 7h5a3.5 3.5 0 0 1 0 7H6' }))

export const Wallet = createIcon(
  h('path', { d: 'M20 12V8H6a2 2 0 0 1-2-2c0-1.1.9-2 2-2h12v4' }),
  h('path', { d: 'M4 6v12c0 1.1.9 2 2 2h14v-4' }),
  h('path', { d: 'M18 12a2 2 0 0 0-2 2c0 1.1.9 2 2 2h4v-4h-4z' })
)

export const ShoppingBag = createIcon(
  h('path', { d: 'M6 2L3 6v14a2 2 0 0 0 2 2h14a2 2 0 0 0 2-2V6l-3-4z' }),
  h('line', { x1: 3, y1: 6, x2: 21, y2: 6 }),
  h('path', { d: 'M16 10a4 4 0 0 1-8 0' })
)

export const ShoppingCart = createIcon(
  h('circle', { cx: 9, cy: 21, r: 1 }),
  h('circle', { cx: 20, cy: 21, r: 1 }),
  h('path', { d: 'M1 1h4l2.68 13.39a2 2 0 0 0 2 1.61h9.72a2 2 0 0 0 2-1.61L23 6H6' })
)

export const Bell = createIcon(
  h('path', { d: 'M18 8A6 6 0 0 0 6 8c0 7-3 9-3 9h18s-3-2-3-9' }),
  h('path', { d: 'M13.73 21a2 2 0 0 1-3.46 0' })
)

export const Message = createIcon(h('path', { d: 'M21 15a2 2 0 0 1-2 2H7l-4 4V5a2 2 0 0 1 2-2h14a2 2 0 0 1 2 2z' }))

export const Promotion = createIcon(
  h('circle', { cx: 12, cy: 12, r: 10 }),
  h('line', { x1: 12, y1: 16, x2: 12, y2: 12 }),
  h('line', { x1: 12, y1: 8, x2: 12.01, y2: 8 })
)

export const Lock = createIcon(
  h('rect', { x: 3, y: 11, width: 18, height: 11, rx: 2, ry: 2 }),
  h('path', { d: 'M7 11V7a5 5 0 0 1 10 0v4' })
)

export const Unlock = createIcon(
  h('rect', { x: 3, y: 11, width: 18, height: 11, rx: 2, ry: 2 }),
  h('path', { d: 'M7 11V7a5 5 0 0 1 9.9-1' })
)

export const Check = createIcon(h('polyline', { points: '20 6 9 17 4 12' }))

export const Warning = createIcon(
  h('path', { d: 'M10.29 3.86L1.82 18a2 2 0 0 0 1.71 3h16.94a2 2 0 0 0 1.71-3L13.71 3.86a2 2 0 0 0-3.42 0z' }),
  h('line', { x1: 12, y1: 9, x2: 12, y2: 13 }),
  h('line', { x1: 12, y1: 17, x2: 12.01, y2: 17 })
)

export const Delete = createIcon(
  h('polyline', { points: '3 6 5 6 21 6' }),
  h('path', { d: 'M19 6v14a2 2 0 0 1-2 2H7a2 2 0 0 1-2-2V6m3 0V4a2 2 0 0 1 2-2h4a2 2 0 0 1 2 2v2' }),
  h('line', { x1: 10, y1: 11, x2: 10, y2: 17 }),
  h('line', { x1: 14, y1: 11, x2: 14, y2: 17 })
)

export const Edit = createIcon(h('path', { d: 'M11 4H4a2 2 0 0 0-2 2v14a2 2 0 0 0 2 2h14a2 2 0 0 0 2-2v-7M18.5 2.5a2.121 2.121 0 0 1 3 3L12 15l-4 1 1-4 9.5-9.5z' }))

export const Plus = createIcon(
  h('line', { x1: 12, y1: 5, x2: 12, y2: 19 }),
  h('line', { x1: 5, y1: 12, x2: 19, y2: 12 })
)

export const List = createIcon(
  h('line', { x1: 8, y1: 6, x2: 21, y2: 6 }),
  h('line', { x1: 8, y1: 12, x2: 21, y2: 12 }),
  h('line', { x1: 8, y1: 18, x2: 21, y2: 18 }),
  h('line', { x1: 3, y1: 6, x2: 3.01, y2: 6 }),
  h('line', { x1: 3, y1: 12, x2: 3.01, y2: 12 }),
  h('line', { x1: 3, y1: 18, x2: 3.01, y2: 18 })
)

export const Phone = createIcon(h('path', { d: 'M22 16.92v3a2 2 0 0 1-2.18 2 19.79 19.79 0 0 1-8.63-3.07 19.5 19.5 0 0 1-6-6 19.79 19.79 0 0 1-3.07-8.67A2 2 0 0 1 4.11 2h3a2 2 0 0 1 2 1.72 12.84 12.84 0 0 0 .7 2.81 2 2 0 0 1-.45 2.11L8.09 9.91a16 16 0 0 0 6 6l1.27-1.27a2 2 0 0 1 2.11-.45 12.84 12.84 0 0 0 2.81.7A2 2 0 0 1 22 16.92z' }))

export const Postcard = createIcon(
  h('path', { d: 'M4 4h16c1.1 0 2 .9 2 2v12c0 1.1-.9 2-2 2H4c-1.1 0-2-.9-2-2V6c0-1.1.9-2 2-2z' }),
  h('polyline', { points: '22,6 12,13 2,6' })
)

export const Sunny = createIcon(
  h('circle', { cx: 12, cy: 12, r: 5 }),
  h('line', { x1: 12, y1: 1, x2: 12, y2: 3 }),
  h('line', { x1: 12, y1: 21, x2: 12, y2: 23 }),
  h('line', { x1: 4.22, y1: 4.22, x2: 5.64, y2: 5.64 }),
  h('line', { x1: 18.36, y1: 18.36, x2: 19.78, y2: 19.78 }),
  h('line', { x1: 1, y1: 12, x2: 3, y2: 12 }),
  h('line', { x1: 21, y1: 12, x2: 23, y2: 12 }),
  h('line', { x1: 4.22, y1: 19.78, x2: 5.64, y2: 18.36 }),
  h('line', { x1: 18.36, y1: 5.64, x2: 19.78, y2: 4.22 })
)

export const Moon = createIcon(h('path', { d: 'M21 12.79A9 9 0 1 1 11.21 3 7 7 0 0 0 21 12.79z' }))

export const TrendCharts = createIcon(h('polyline', { points: '22 12 18 12 15 21 9 3 6 12 2 12' }))

export const DataAnalysis = createIcon(
  h('line', { x1: 18, y1: 20, x2: 18, y2: 10 }),
  h('line', { x1: 12, y1: 20, x2: 12, y2: 4 }),
  h('line', { x1: 6, y1: 20, x2: 6, y2: 14 })
)

export const Ticket = createIcon(
  h('path', { d: 'M2 9a3 3 0 0 1 0 6v2a2 2 0 0 0 2 2h16a2 2 0 0 0 2-2v-2a3 3 0 0 1 0-6V7a2 2 0 0 0-2-2H4a2 2 0 0 0-2 2Z' }),
  h('path', { d: 'M13 5v2' }),
  h('path', { d: 'M13 17v2' }),
  h('path', { d: 'M13 11v2' })
)

export const Document = createIcon(
  h('path', { d: 'M14 2H6a2 2 0 0 0-2 2v16a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2V8z' }),
  h('polyline', { points: '14 2 14 8 20 8' }),
  h('line', { x1: 16, y1: 13, x2: 8, y2: 13 }),
  h('line', { x1: 16, y1: 17, x2: 8, y2: 17 }),
  h('polyline', { points: '10 9 9 9 8 9' })
)

export const HomeFilled = createIcon(
  h('path', { d: 'M3 9l9-7 9 7v11a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2z' }),
  h('polyline', { points: '9 22 9 12 15 12 15 22' })
)

export const Coordinate = createIcon(
  h('path', { d: 'M21 10c0 7-9 13-9 13s-9-6-9-13a9 9 0 0 1 18 0z' }),
  h('circle', { cx: 12, cy: 10, r: 3 })
)

export const QuestionFilled = createIcon(
  h('circle', { cx: 12, cy: 12, r: 10 }),
  h('path', { d: 'M9.09 9a3 3 0 0 1 5.83 1c0 2-3 3-3 3' }),
  h('line', { x1: 12, y1: 17, x2: 12.01, y2: 17 })
)

export const Star = createIcon(h('polygon', { points: '12 2 15.09 8.26 22 9.27 17 14.14 18.18 21.02 12 17.77 5.82 21.02 7 14.14 2 9.27 8.91 8.26 12 2' }))

export const SwitchButton = createIcon(
  h('rect', { x: 1, y: 5, width: 22, height: 14, rx: 7, ry: 7 }),
  h('circle', { cx: 16, cy: 12, r: 3 })
)

export const Home = HomeFilled
