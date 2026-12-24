import { ChangeDetectorRef, Component, OnDestroy, OnInit, inject } from '@angular/core';
import { FormControl, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router } from '@angular/router';
import { describeFailure, MenuCategory, MenuSettings, YourMenuApi } from '../../yourmenu-api';
import { contrastingText } from '../menu/contrasting-text';

@Component({
  imports: [ReactiveFormsModule],
  templateUrl: './admin-customization.html',
})
export class AdminCustomization implements OnInit, OnDestroy {
  protected readonly api = inject(YourMenuApi);
  private readonly change = inject(ChangeDetectorRef);
  private readonly router = inject(Router);
  protected readonly textColor = contrastingText;
  protected readonly form = new FormGroup({
    description: new FormControl('', { nonNullable: true, validators: Validators.maxLength(400) }),
    primaryColor: new FormControl('#4b6175', { nonNullable: true }),
    backgroundColor: new FormControl('#f4f2ed', { nonNullable: true }),
  });
  protected categories: MenuCategory[] = [];
  protected visible = new Set<string>();
  protected settings: MenuSettings | null = null;
  protected previews: Partial<Record<'logo' | 'cover', string>> = {};
  protected busy = false;
  protected error = '';
  protected message = '';
  private destroyed = false;

  ngOnInit() { void this.load(); }

  ngOnDestroy() {
    this.destroyed = true;
    Object.values(this.previews).forEach(url => URL.revokeObjectURL(url));
  }

  protected load() {
    return this.perform(async () => {
      const [settings, categories] = await Promise.all([this.api.menuDraft(), this.api.categories()]);
      this.settings = settings;
      this.categories = categories;
      this.visible = new Set(settings.visibleCategories ?? categories.map(category => category.categoryId));
      this.form.patchValue({
        description: settings.description ?? '',
        primaryColor: settings.primaryColor ?? '#4b6175',
        backgroundColor: settings.backgroundColor ?? '#f4f2ed',
      });
    });
  }

  protected toggle(category: MenuCategory, checked: boolean) {
    if (checked) this.visible.add(category.categoryId);
    else this.visible.delete(category.categoryId);
  }

  protected upload(kind: 'logo' | 'cover', input: HTMLInputElement) {
    const file = input.files?.[0];
    input.value = '';
    if (!file || !this.settings) return;
    return this.perform(async () => {
      const { mediaId } = await this.api.uploadMenuBranding(kind, file);
      if (this.destroyed) return;
      const previous = this.previews[kind];
      if (previous) URL.revokeObjectURL(previous);
      this.previews[kind] = URL.createObjectURL(file);
      const field = kind === 'logo' ? 'logoId' : 'coverId';
      if (this.settings) this.settings = { ...this.settings, [field]: mediaId };
      this.message = 'Imagem gravada no rascunho.';
    });
  }

  protected save(publish: boolean) {
    const settings = this.settings;
    if (!settings || this.form.invalid) return;
    return this.perform(async () => {
      const visible = [...this.visible];
      const allVisible = visible.length === this.categories.length;
      this.settings = await this.api.saveMenuDraft({
        ...settings,
        ...this.form.getRawValue(),
        visibleCategories: allVisible && settings.visibleCategories === null ? null : visible,
      });
      this.message = 'Rascunho salvo.';
      if (publish) {
        await this.api.publishMenu();
        this.message = 'Cardápio publicado.';
      }
    });
  }

  private async perform(action: () => Promise<void>) {
    if (this.busy) return;
    this.busy = true;
    this.error = '';
    this.message = '';
    try {
      await action();
    } catch (failure) {
      this.error = describeFailure(failure);
      if ((failure as { status?: number })?.status === 401) {
        await this.router.navigate(this.api.route('equipe'), { queryParams: { painel: 'personalizacao' } });
      }
    } finally {
      this.busy = false;
      this.change.markForCheck();
    }
  }
}
