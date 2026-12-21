import { TestBed } from '@angular/core/testing';

import { LocalizedLanguagesService } from './localized-languages.service';

describe('LocalizedLanguagesService', () => {
  let service: LocalizedLanguagesService;

  beforeEach(() => {
    TestBed.configureTestingModule({});
    service = TestBed.inject(LocalizedLanguagesService);
  });

  it('should be created', () => {
    expect(service).toBeTruthy();
  });
});
