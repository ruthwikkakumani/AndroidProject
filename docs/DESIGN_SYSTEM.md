# FindIt design system

FindIt should feel like a precise campus tool: stone paper, ink text, one pine accent. Decoration does not carry the interface. Type, spacing, and a single primary action do.

Tokens live in `ui/theme` (`Theme.kt`, `Space.kt`, `Motion.kt`) and are applied through `ui/components` before any screen uses them.

## Color

Light surfaces are warm stone (`#F5F4F1`) with white cards and a hairline (`#E3E0D8`). Text is ink (`#1C1E1B`). The only accent is pine (`#0E6848`), used for the primary action, selection, and the wordmark. Lost reports use clay (`#8E3D2F` on `#F8E7E3`). Found reports reuse pine.

Dark mode is warm black (`#101210`) with lifted cards (`#1C1E1B`) and a mist accent (`#8ED4B3` on `#063526`). It is the same roles, not a second palette.

Contrast targets, checked as relative luminance:

| Pair | Ratio | Use |
| --- | --- | --- |
| Ink `#1C1E1B` on stone `#F5F4F1` | 15.3:1 | Body |
| `#5C584F` on stone | 6.4:1 | Secondary text |
| White on pine `#0E6848` | 6.8:1 | Primary buttons |
| Pine on stone | 6.2:1 | Accent text |
| Clay `#8E3D2F` on white | 7.4:1 | Lost labels |
| `#073D2A` on `#D7F3E6` | 10.4:1 | Accent containers |
| Mist `#8ED4B3` on `#101210` | 11.0:1 | Dark accent text |
| `#063526` on mist | 7.9:1 | Dark primary buttons |
| `#C9C5BB` on `#101210` | 10.9:1 | Dark secondary text |
| `#F3F2EC` on `#101210` | 16.8:1 | Dark body |
| Outline `#6E6A62` on white | 5.4:1 | Text-field and control borders |
| Error `#B42318` on white | 6.6:1 | Errors |

Card hairlines are not the only way to see a report: the title is the identifier. Input borders and filled buttons use the pairs above, which clear 3:1 for UI boundaries and 4.5:1 for text.

## Type

One sans scale. Display and headlines are semibold with tight tracking. Body is 16/24. Labels stay at 11–14sp so they can grow with the system font scale. Nothing in a screen is locked to a height that would clip text at 200%.

## Space and shape

`FindItSpace` is a 4/8dp grid: 4, 8, 12, 16, 24, 32, 40. Screen insets are 20dp, 32dp on wide windows. Touch targets are at least 48dp (`touch`), and the primary button is 52dp (`touchLg`).

Corners are 6, 8, 12, 16, and 20dp. Cards are white (or lifted in dark) with a 1dp hairline and no shadow.

## Motion

`FindItMotion` uses short springs (`DampingRatioNoBouncy`, medium stiffness). Navigation is a shared-axis fade plus a 1/16 slide. Tab selection scales with the same spring. The post-success check settles with a softer spring. Skeleton shimmer and the live-location dot are the only loops, and they hold still when the system animator or transition scale is 0.

## Iconography

Material outlined icons, 20–24dp, one stroke. The wordmark is a pine square with an F, hidden from TalkBack so the readable name is “FindIt”. Category symbols share that stroke, including the bottle drawn to the same 24dp grid. Empty states use one icon, a title, and one sentence.

## UX laws

| Law | Decision |
| --- | --- |
| Fitts | Primary actions are full-width and at least 52dp. Send, attach, settings, and navigation icons are 48dp. The main action sits in the board, in thumb reach, rather than in a second floating control. |
| Hick | Each screen has one filled action. Home tools (scan, map, messages) are quiet text buttons. Filters, account details, and scanner help open only when asked. |
| Jakob | Bottom navigation, segmented Lost/Found control, top app bar with back, sheets for filters and checks, and a composer pinned to the keyboard. |
| Miller | Boards chunk into search, one category row, the board switch, then reports. Post and scan show three progress steps, not the whole form as one block. |
| Tesler | The app picks the open board, trims long fields, suggests colleges, and keeps private details off the public card. The student does not choose a layout. |
| Doherty | Buttons call through immediately. Haptics fire on the primary action, board switch, and send-level confirms. Boards show skeletons instead of a blank wait. Chat delivery state updates in place. |
| Aesthetic-usability | One accent, aligned type, and hairline cards. The same header, card, notice, and empty state appear on every screen. |
| Von Restorff | One filled button per screen: Create account, Report a lost item or Post an item you found, Review report, Use in a lost report. |
| Proximity and common region | A report card keeps the photo, name, place, and time together. Meta sits on one line. The board switch sits directly above the list it changes. |
| Similarity | Lost and found differ by label color only. Every card, field, and sheet uses the same radius and border. |
| Serial position | The wordmark and the task headline are first. The primary action follows the board switch, before the list. Destructive confirms stay at the end of a dialog. |
| Peak-end | Posting ends on a quiet confirmation with a check, a haptic, and a direct path to the report. A completed handover is stated in the conversation, not with a second celebration. |
| Goal-gradient | Welcome, post, and scan show a three-part progress track that fills as the task advances. |
| Postel | Names, email, and campus text are length-capped and trimmed. College suggestions accept a typed name. Search accepts partial words. |

## Accessibility

Icons that act have content descriptions (`Back`, `Clear search`, `Filters`, `Notifications`, `Account settings`, `Meeting location`, `Ownership checks`). Decorative marks are removed from the TalkBack tree. Headings are marked so the order is title, then section, then controls. Status chips expose “Lost”, “Found”, or “Reunited”. Layouts use `heightIn(min)` and wrapping text so 200% font scale reflows instead of clipping. Both themes keep the pairs in the table above.
