export interface NavItem {
  label: string;
  route: string;
  icone: string;
  badge?: number;
}

export interface SectionNav {
  titre?: string;
  items: NavItem[];
}
