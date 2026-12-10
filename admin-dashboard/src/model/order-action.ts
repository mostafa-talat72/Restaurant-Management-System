/**
 * Describes one task button shown for an order.
 *
 * The label is stored as a translation key so language switching keeps
 * working; the component resolves it with the translate pipe.
 */
export interface OrderAction {
  /** Translation key for the button label. */
  labelKey: string;

  /** Font Awesome icon class, for example `fa-check`. */
  icon: string;

  /** Bootstrap button style, for example `btn-success`. */
  cssClass: string;

  /**
   * Decision sent to the task-completion endpoint.
   * Omitted for workflow steps that do not have a reject branch.
   */
  decision?: boolean;
}
