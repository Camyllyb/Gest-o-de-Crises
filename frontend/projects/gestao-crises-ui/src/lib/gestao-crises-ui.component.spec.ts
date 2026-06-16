import { ComponentFixture, TestBed } from '@angular/core/testing';

import { GestaoCrisesUiComponent } from './gestao-crises-ui.component';

describe('GestaoCrisesUiComponent', () => {
  let component: GestaoCrisesUiComponent;
  let fixture: ComponentFixture<GestaoCrisesUiComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [GestaoCrisesUiComponent]
    })
    .compileComponents();
    
    fixture = TestBed.createComponent(GestaoCrisesUiComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
