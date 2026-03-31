import { ComponentFixture, TestBed } from '@angular/core/testing';

import { Stub404Component } from './stub-404.component';

describe('Stub404Component', () => {
  let component: Stub404Component;
  let fixture: ComponentFixture<Stub404Component>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [Stub404Component]
    })
    .compileComponents();

    fixture = TestBed.createComponent(Stub404Component);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
