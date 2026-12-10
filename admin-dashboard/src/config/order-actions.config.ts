import { OrderAction } from 'src/model/order-action';

/**
 * Task actions available for each order status.
 *
 * Keeping the mapping here keeps the pending-orders table and the
 * order-details page in sync. `decision` is present only for the workflow
 * steps that expose a reject branch; preparation and delivery ignore it.
 */
export const ORDER_ACTIONS: Record<string, OrderAction[]> = {
  PENDING_KITCHEN_REVIEW: [
    {
      labelKey: 'pendingOrders.accept',
      icon: 'fa-check',
      cssClass: 'btn-success',
      decision: true
    },
    {
      labelKey: 'pendingOrders.reject',
      icon: 'fa-times',
      cssClass: 'btn-outline-danger',
      decision: false
    }
  ],
  PENDING_PAYMENT: [
    {
      labelKey: 'pendingOrders.markPaid',
      icon: 'fa-check',
      cssClass: 'btn-success',
      decision: true
    },
    {
      labelKey: 'pendingOrders.reject',
      icon: 'fa-times',
      cssClass: 'btn-outline-danger',
      decision: false
    }
  ],
  PREPARING: [
    {
      labelKey: 'pendingOrders.markReady',
      icon: 'fa-check',
      cssClass: 'btn-success'
    }
  ],
  OUT_FOR_DELIVERY: [
    {
      labelKey: 'pendingOrders.delivered',
      icon: 'fa-check',
      cssClass: 'btn-success'
    }
  ]
};

/** Stable reference used for statuses that have no task actions. */
const NO_ACTIONS: OrderAction[] = [];

/**
 * Returns the task actions for a status code.
 * The arrays come from the module-level config, so their references stay
 * stable and `*ngFor` does not rebuild the buttons on every change detection.
 */
export function getOrderActions(statusCode: string): OrderAction[] {
  return ORDER_ACTIONS[statusCode] ?? NO_ACTIONS;
}

/** TrackBy helper that keeps button DOM nodes stable between renders. */
export function trackByActionLabel(_index: number, action: OrderAction): string {
  return action.labelKey;
}
