import { Component } from '@angular/core';
import { RouterOutlet } from '@angular/router';

@Component({
  selector: 'app-root',
  standalone: true,
  imports: [RouterOutlet],
  template: `
    <div style="max-width: 600px; margin: 20px auto; padding: 20px;">
      <router-outlet></router-outlet>
    </div>
  `,
  styles: []
})
export class AppComponent { }
