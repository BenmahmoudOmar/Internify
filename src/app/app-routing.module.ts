import { NgModule } from '@angular/core';
import { RouterModule, Routes } from '@angular/router';
import { AuthGuard } from './front-office/_services/guards/auth.guard';
import { UnauthorizedComponent } from './front-office/_services/pages/unauthorized/unauthorized.component';







const routes: Routes = [
  
  { path: 'front-office', loadChildren: () => import('./front-office/front-office.module').then(m => m.FrontOfficeModule) },
  { path: 'back-office', loadChildren: () => import('./back-office/back-office.module').then(m => m.BackOfficeModule), canActivate: [AuthGuard]  },
  { path: 'unauthorized', component: UnauthorizedComponent },

  { path: '', redirectTo: '/front-office', pathMatch: 'full' }, // Default route

];

@NgModule({
  imports: [RouterModule.forRoot(routes)],
  exports: [RouterModule]
})
export class AppRoutingModule { }
