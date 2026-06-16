import { TestBed } from '@angular/core/testing';

import { GestaoCrisesUiService } from './gestao-crises-ui.service';

describe('GestaoCrisesUiService', () => {
  let service: GestaoCrisesUiService;

  beforeEach(() => {
    TestBed.configureTestingModule({});
    service = TestBed.inject(GestaoCrisesUiService);
  });

  it('should be created', () => {
    expect(service).toBeTruthy();
  });
});
