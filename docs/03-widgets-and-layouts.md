# 03 · Widget Catalog & Layouts

All built-in widgets live under `org.julihyro.studios.widgetengine.api`.

## Layout Containers (`LayoutWidgets`)
| Widget | Purpose | Key Options |
| :--- | :--- | :--- |
| `Column` | Vertical flex stack | `setPadding(...)`, `setGap(px)`, `setCrossAlignment(...)`, child `setFlexWeight(w)` |
| `Row` | Horizontal flex stack | `setPadding(...)`, `setGap(px)`, `setCrossAlignment(...)`, child `setFlexWeight(w)` |
| `Stack` | Overlapping children in insertion order | `setPadding(...)` |
| `Panel` | Rounded styled `Stack` with background & border | `setBackground(argb)`, `setBorder(argb, thickness)` |
| `Spacer` | Empty space filler or flex push | `new Spacer(w, h).setFlexWeight(1.0)` |

## Basic Controls (`BasicWidgets`)
| Widget | Purpose | Key API |
| :--- | :--- | :--- |
| `Label` | Single-line text | `setText(...)`, `setColor(argb)`, `setShadow(bool)` |
| `Button` | Clickable action button | `new Button(label, onClick)`, `setPrimary(true)`, `setPreferredSize(w, h)` |
| `TextInput` | Single-line editable text box with focus ring | `setValue(...)`, `setOnChanged(consumer)`, `setMaxLength(n)` |

## Scrolling, Virtualization & Tabs
| Widget | Purpose | Key API |
| :--- | :--- | :--- |
| `ScrollView` | Smooth vertical scroll container with scissor clip + scrollbar | `setScrollY(y)`, mouse wheel & thumb drag |
| `VirtualList<T>` | Viewport-culled list for 10,000+ rows at high FPS | `setItems(list)`, `setOnSelect((item, idx) -> ...)`, custom `RowRenderer<T>` |
| `TabContainer` | Lazy-built multi-tab container preserving independent state per tab | `addTab(id, title, () -> widget)`, `selectTab(idx)` |
