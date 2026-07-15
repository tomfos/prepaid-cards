import { Component, computed, input, output } from "@angular/core";
import { AppIcon } from "../icon/icon";

@Component({
  selector: "app-pagination",
  imports: [AppIcon],
  templateUrl: "./pagination.html",
  styleUrl: "./pagination.scss",
})
export class Pagination {
  readonly page = input.required<number>();
  readonly totalElements = input.required<number>();
  readonly taillePage = input<number>(10);
  readonly pageChange = output<number>();

  readonly totalPages = computed(() => Math.max(1, Math.ceil(this.totalElements() / this.taillePage())));
  readonly debut = computed(() => (this.totalElements() === 0 ? 0 : (this.page() - 1) * this.taillePage() + 1));
  readonly fin = computed(() => Math.min(this.page() * this.taillePage(), this.totalElements()));

  precedent(): void {
    if (this.page() > 1) this.pageChange.emit(this.page() - 1);
  }
  suivant(): void {
    if (this.page() < this.totalPages()) this.pageChange.emit(this.page() + 1);
  }
}
