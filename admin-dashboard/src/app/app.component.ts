import { AfterViewInit, Component, ElementRef, ViewChild } from '@angular/core';
import { NavigationEnd, Router } from '@angular/router';
import { filter } from 'rxjs/operators';

@Component({
  selector: 'app-root',
  templateUrl: './app.component.html',
  styleUrls: ['./app.component.css']
})
export class AppComponent implements AfterViewInit {

  @ViewChild('spinner') spinner!: ElementRef<HTMLElement>;

  constructor(private router: Router) {
  }

  ngAfterViewInit(): void {
    // main.js removes the spinner before Angular renders it, so hide it here as well
    this.spinner.nativeElement.classList.remove('show');

    // main.js runs WOW once at boot, before routed views exist; re-init so their .wow elements are revealed
    this.router.events
      .pipe(filter(event => event instanceof NavigationEnd))
      .subscribe(() => setTimeout(() => {
        const wow = (window as any).WOW;
        if (typeof wow === 'function') {
          new wow().init();
        }
      }));
  }
}
