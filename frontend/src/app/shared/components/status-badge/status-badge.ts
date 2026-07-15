import { Component, input } from "@angular/core";
import { ToneBadge } from "../../../core/utils";

@Component({
  selector: "app-status-badge",
  template: `<span class="badge" [class]="'badge-' + tone()">{{ label() }}</span>`,
})
export class StatusBadge {
  readonly label = input.required<string>();
  readonly tone = input<ToneBadge>("neutral");
}
